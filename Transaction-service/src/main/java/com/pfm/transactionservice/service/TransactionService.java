package com.pfm.transactionservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pfm.pfmcommon.context.UserContext;
import com.pfm.transactionservice.Entity.Transaction;
import com.pfm.transactionservice.Mapper.TransactionMapper;
import com.pfm.transactionservice.config.RabbitMqConfig;
import com.pfm.transactionservice.dto.MonthStatsDTO;
import com.pfm.transactionservice.feign.AccountFeignClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class TransactionService {
    @Autowired
    private TransactionMapper transactionMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AccountFeignClient accountFeignClient;

    @Transactional
    public String recordTransaction(Transaction transaction) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("未登录，无法记账");
        }
        transaction.setUserId(currentUserId);

        // 0. 校验账户是否存在且属于当前用户
        var accResult = accountFeignClient.getAccount(transaction.getAccountId());
        if (accResult.getData() == null) {
            throw new IllegalArgumentException("账户不存在");
        }
        Long accountOwnerId = Long.valueOf(accResult.getData().get("userId").toString());
        if (!Objects.equals(currentUserId, accountOwnerId)) {
            throw new SecurityException("无权使用该账户记账");
        }

        // 1. 补全时间并落库记账流水
        if (transaction.getTransactionTime() == null) {
            transaction.setTransactionTime(LocalDateTime.now());
        }
        transactionMapper.insert(transaction);

        // 2. 异步通知账户微服务更新余额
        Map<String, Object> accountMsg = new HashMap<>();
        accountMsg.put("accountId", transaction.getAccountId());
        accountMsg.put("amount", transaction.getAmount());
        accountMsg.put("userId", transaction.getUserId());
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.TRANSACTION_EXCHANGE,
                RabbitMqConfig.ACCOUNT_UPDATE_RK,
                accountMsg
        );

        // 3. 异步通知预算微服务更新预算
        Map<String, Object> budgetMsg = new HashMap<>();
        budgetMsg.put("userId", transaction.getUserId());
        budgetMsg.put("categoryId", transaction.getCategoryId());
        budgetMsg.put("amount", transaction.getAmount());
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.TRANSACTION_EXCHANGE,
                RabbitMqConfig.BUDGET_UPDATE_RK,
                budgetMsg
        );

        return "记账流水已生成，后台正在异步同步资产与预算";
    }

    @Transactional
    public String deleteTransaction(Long id) {
        Long currentUserId = UserContext.getUserId();
        // 1. 先查出这条流水，拿回当时的数据
        Transaction transaction = transactionMapper.selectById(id);
        if (transaction == null) {
            return "账单流水不存在";
        }
        if (currentUserId == null || !currentUserId.equals(transaction.getUserId())) {
            throw new SecurityException("无权删除该交易记录");
        }

        // 2. 删除本地流水记录
        transactionMapper.deleteById(id);

        // 3. 异步通知账户微服务退回余额
        Map<String, Object> accountRefundMsg = new HashMap<>();
        accountRefundMsg.put("accountId", transaction.getAccountId());
        accountRefundMsg.put("amount", transaction.getAmount());
        accountRefundMsg.put("userId", transaction.getUserId());
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.TRANSACTION_EXCHANGE,
                RabbitMqConfig.ACCOUNT_REFUND_RK,
                accountRefundMsg
        );

        // 4. 异步通知预算微服务扣减已花额度
        String budgetMonth = transaction.getTransactionTime().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        Map<String, Object> budgetRefundMsg = new HashMap<>();
        budgetRefundMsg.put("userId", transaction.getUserId());
        budgetRefundMsg.put("categoryId", transaction.getCategoryId());
        budgetRefundMsg.put("amount", transaction.getAmount());
        budgetRefundMsg.put("month", budgetMonth);
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.TRANSACTION_EXCHANGE,
                RabbitMqConfig.BUDGET_REFUND_RK,
                budgetRefundMsg
        );

        return "账单流水撤销已提交，余额与当月预算额度正在后台回滚";
    }

    /**
     * 历史账单查询与月度收支统计
     */
    public MonthStatsDTO getMonthStatsAndBills(Long userId, String month, Integer categoryId, int pageNo, int pageSize) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("未登录，无法查看账单");
        }
        userId = currentUserId;
        MonthStatsDTO dto = new MonthStatsDTO();

        String[] yearMonth = month.split("-");
        int year = Integer.parseInt(yearMonth[0]);
        int monthVal = Integer.parseInt(yearMonth[1]);
        LocalDateTime startOfMonth = LocalDateTime.of(year, monthVal, 1, 0, 0, 0);
        LocalDateTime endOfMonth = startOfMonth.plusMonths(1);

        LambdaQueryWrapper<Transaction> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Transaction::getUserId, userId)
                .ge(Transaction::getTransactionTime, startOfMonth)
                .lt(Transaction::getTransactionTime, endOfMonth);

        if (categoryId != null) {
            queryWrapper.eq(Transaction::getCategoryId, categoryId);
        }

        List<Transaction> allTransactionsOfMonth = transactionMapper.selectList(queryWrapper);

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;

        for (Transaction tx : allTransactionsOfMonth) {
            if (tx.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                income = income.add(tx.getAmount());
            } else {
                expense = expense.add(tx.getAmount().abs());
            }
        }
        dto.setTotalIncome(income);
        dto.setTotalExpense(expense);

        queryWrapper.orderByDesc(Transaction::getTransactionTime);
        Page<Transaction> pageParam = new Page<>(pageNo, pageSize);
        Page<Transaction> resultPage = transactionMapper.selectPage(pageParam, queryWrapper);

        dto.setBillPage(resultPage);

        return dto;
    }
}
