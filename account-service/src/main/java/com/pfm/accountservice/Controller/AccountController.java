package com.pfm.accountservice.Controller;

import com.pfm.accountservice.Entity.Account;
import com.pfm.accountservice.Service.AccountService;
import com.pfm.pfmcommon.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/account")
public class AccountController {

    @GetMapping("/health")
    public String healthCheck() {
        return "账户微服务运行正常！Hello PFM!";
    }
    @Autowired
    private AccountService accountService;

    @GetMapping("/list")
    public Result<List<Account>> listAccounts() {
        List<Account> accounts = accountService.getUserAccounts();
        return Result.success(accounts);
    }

    @GetMapping("/{id}")
    public Result<Account> getAccount(@PathVariable Long id) {
        Account account = accountService.getAccountById(id);
        if (account == null) {
            return Result.fail("账户不存在");
        }
        return Result.success(account);
    }

    @PostMapping("/create")
    public Result<String> createAccount(@RequestBody Account account) {
        boolean success = accountService.createAccount(account);
        return Result.success();
    }
    @PutMapping("/updateBalance")
    public Result<Boolean> updateBalance(@RequestParam Long accountId, @RequestParam BigDecimal amount) {
        boolean success = accountService.updateBalance(accountId, amount);
        return Result.success(success); // 用 Result 包裹布尔值
    }
    @PutMapping("/refundBalance")
    public Result<Boolean> refundBalance(@RequestParam Long accountId, @RequestParam BigDecimal amount) {
        boolean success = accountService.refundBalance(accountId, amount);
        return Result.success(success); // 用 Result 包裹布尔值
    }
}
