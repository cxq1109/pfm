package com.pfm.budgetservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pfm.budgetservice.entity.Budget;
import com.pfm.budgetservice.mapper.BudgetMapper;
import com.pfm.pfmcommon.context.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Service
public class BudgetService {

    private static final Logger log = LoggerFactory.getLogger(BudgetService.class);

    @Autowired
    private BudgetMapper budgetMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public String updateAndCheckBudget(Long userId, Integer categoryId, BigDecimal amount) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("未登录");
        }
        userId = currentUserId;
        // 收入不占用预算额度，直接放行
        if (amount.compareTo(BigDecimal.ZERO) >= 0) {
            log.info("收入流水不计入预算，userId={}, amount={}", userId, amount);
            return "收入记账已处理（不计入预算额度）";
        }

        String currentMonth = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        String redisKey = "budget:" + userId + ":" + categoryId + ":" + currentMonth;

        // 从 Redis 获取缓存的已消费金额（以 String 存储，保留 BigDecimal 精度）
        String cachedValue = (String) redisTemplate.opsForValue().get(redisKey);
        Budget budget = null;
        BigDecimal currentSpent;

        if (cachedValue == null) {
            LambdaQueryWrapper<Budget> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Budget::getUserId, userId)
                    .eq(Budget::getCategoryId, categoryId)
                    .eq(Budget::getMonth, currentMonth);
            budget = budgetMapper.selectOne(queryWrapper);

            if (budget == null) {
                return "预算内消费安稳（未设置当月该分类预算）";
            }
            currentSpent = budget.getCurrentSpent();
            // 以字符串存储完整精度
            redisTemplate.opsForValue().set(redisKey, currentSpent.toString(), 1, TimeUnit.DAYS);
        } else {
            currentSpent = new BigDecimal(cachedValue);
        }

        // 计算新的已花总额（amount 是负数，取绝对值累加）
        BigDecimal newSpent = currentSpent.add(amount.abs());

        // 更新 Redis 缓存
        redisTemplate.opsForValue().set(redisKey, newSpent.toString(), 1, TimeUnit.DAYS);

        // 更新 MySQL
        if (budget == null) {
            LambdaQueryWrapper<Budget> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Budget::getUserId, userId)
                    .eq(Budget::getCategoryId, categoryId)
                    .eq(Budget::getMonth, currentMonth);
            budget = budgetMapper.selectOne(queryWrapper);
        }
        if (budget == null) {
            return "预算记录已不存在";
        }
        budget.setCurrentSpent(newSpent);
        budgetMapper.updateById(budget);

        // 判断是否超支
        if (budget.getBudgetAmount() != null && newSpent.compareTo(budget.getBudgetAmount()) > 0) {
            BigDecimal exceedAmount = newSpent.subtract(budget.getBudgetAmount());
            return "【预算预警】您本月的该分类消费已超支 " + exceedAmount + " 元！";
        }

        return "预算内消费安稳";
    }

    @Transactional
    public boolean refundBudget(Long userId, Integer categoryId, BigDecimal amount, String month) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("未登录");
        }
        userId = currentUserId;
        // 收入撤销不影响预算
        if (amount.compareTo(BigDecimal.ZERO) >= 0) {
            return true;
        }

        String redisKey = "budget:" + userId + ":" + categoryId + ":" + month;

        LambdaQueryWrapper<Budget> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Budget::getUserId, userId)
                .eq(Budget::getCategoryId, categoryId)
                .eq(Budget::getMonth, month);
        Budget budget = budgetMapper.selectOne(queryWrapper);
        if (budget == null) return true;

        BigDecimal newSpent = budget.getCurrentSpent().subtract(amount.abs());
        if (newSpent.compareTo(BigDecimal.ZERO) < 0) {
            newSpent = BigDecimal.ZERO;
        }

        budget.setCurrentSpent(newSpent);
        budgetMapper.updateById(budget);

        redisTemplate.opsForValue().set(redisKey, newSpent.toString(), 1, TimeUnit.DAYS);
        return true;
    }

    @Transactional
    public String saveOrUpdateBudget(Budget budget) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("未登录，无法设置预算");
        }
        budget.setUserId(currentUserId);
        LambdaQueryWrapper<Budget> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Budget::getUserId, budget.getUserId())
                .eq(Budget::getCategoryId, budget.getCategoryId())
                .eq(Budget::getMonth, budget.getMonth());

        Budget existBudget = budgetMapper.selectOne(queryWrapper);

        if (existBudget != null) {
            existBudget.setBudgetAmount(budget.getBudgetAmount());
            budgetMapper.updateById(existBudget);
            String redisKey = "budget:" + budget.getUserId() + ":" + budget.getCategoryId() + ":" + budget.getMonth();
            redisTemplate.delete(redisKey);
            return "预算额度更新成功！";
        } else {
            if (budget.getCurrentSpent() == null) {
                budget.setCurrentSpent(BigDecimal.ZERO);
            }
            budgetMapper.insert(budget);
            return "新预算创建成功！";
        }
    }
}
