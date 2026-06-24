package com.pfm.budgetservice.Controller;

import com.pfm.budgetservice.entity.Budget;
import com.pfm.budgetservice.service.BudgetService;
import com.pfm.pfmcommon.result.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/budget")
public class BudgetController {
    @GetMapping("/health")
    public String health() {
        return "预算微服务运行正常！";
    }
    @Autowired
    private BudgetService budgetService;

    @PutMapping("/updateAndCheck")
    public Result<String> updateAndCheckBudget(
            @RequestParam Long userId,
            @RequestParam Integer categoryId,
            @RequestParam BigDecimal amount) {
        String msg = budgetService.updateAndCheckBudget(userId, categoryId, amount);
        return Result.success(msg);
    }
    @PutMapping("/refund")
    public Result<Boolean> refundBudget(
            @RequestParam Long userId,
            @RequestParam Integer categoryId,
            @RequestParam BigDecimal amount,
            @RequestParam String month) {
        boolean success = budgetService.refundBudget(userId, categoryId, amount, month);
        return Result.success(success);
    }
    @PostMapping("/set")
    public Result<String> setBudget(@RequestBody Budget budget) {
        try {
            String msg = budgetService.saveOrUpdateBudget(budget);
            return Result.success(msg);
        } catch (Exception e) {
            return Result.fail("设置预算失败: " + e.getMessage());
        }
    }
}
