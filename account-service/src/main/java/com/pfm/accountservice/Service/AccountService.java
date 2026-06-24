package com.pfm.accountservice.Service;

import com.pfm.accountservice.Entity.Account;
import com.pfm.accountservice.Mapper.AccountMapper;
import com.pfm.pfmcommon.context.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {
    @Autowired
    private AccountMapper accountMapper;
    /**
     * 创建新账户
     */
    public boolean createAccount(Account account) {
        if (account.getAccountName() == null || account.getAccountName().isBlank()) {
            throw new IllegalArgumentException("账户名称 accountName 不能为空");
        }
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("未登录，无法创建账户");
        }
        account.setUserId(currentUserId);
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }
        if (account.getCurrency() == null) {
            account.setCurrency("CNY");
        }
        if (account.getAccountType() == null) {
            account.setAccountType(1);
        }
        return accountMapper.insert(account) > 0;
    }

    private Account getAccountWithOwnershipCheck(Long accountId) {
        Account account = accountMapper.selectById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("账户不存在");
        }
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null || !currentUserId.equals(account.getUserId())) {
            throw new SecurityException("无权操作该账户");
        }
        return account;
    }

    /**
     * 按ID查询账户（供Feign内部调用，不做权限校验）
     */
    public Account getAccountById(Long accountId) {
        return accountMapper.selectById(accountId);
    }

    /**
     * 查询当前用户的所有账户（供前端列表）
     */
    public List<Account> getUserAccounts() {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId == null) {
            throw new IllegalArgumentException("未登录");
        }
        LambdaQueryWrapper<Account> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Account::getUserId, currentUserId);
        return accountMapper.selectList(queryWrapper);
    }

    /*
    *修改余额接口
     */
    public boolean updateBalance(Long accountId, BigDecimal amount) {
        Account account = getAccountWithOwnershipCheck(accountId);
        // 新余额 = 原余额 + 变动金额（支出时amount为负数，所以直接相加）
        account.setBalance(account.getBalance().add(amount));
        return accountMapper.updateById(account) > 0;
    }
    /*
    *回滚余额接口
     */
    public boolean refundBalance(Long accountId, BigDecimal amount) {
        Account account = getAccountWithOwnershipCheck(accountId);
        // 撤销时：原余额 - 变动金额（因为消费时amount是负数，减去负数等于加上正数，完美退回）
        account.setBalance(account.getBalance().subtract(amount));
        return accountMapper.updateById(account) > 0;
    }
}
