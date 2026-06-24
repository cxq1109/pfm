package com.pfm.transactionservice.Controller;

import com.pfm.pfmcommon.result.Result;
import com.pfm.transactionservice.Entity.Transaction;
import com.pfm.transactionservice.dto.MonthStatsDTO;
import com.pfm.transactionservice.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transaction")
public class TransactionController {
    @Autowired
    private TransactionService transactionService;
    /**
     * 新增记账流水接口
     * POST http://localhost:8020/transaction/add
     */
    @PostMapping("/add")
    public Result<String> addTransaction(@RequestBody Transaction transaction) {
        try {
            String msg = transactionService.recordTransaction(transaction);
            return Result.success(msg); // 成功包裹
        } catch (Exception e) {
            return Result.fail(e.getMessage()); // 捕获异常，包装成标准的失败状态
        }
    }
    @DeleteMapping("/delete")
    public Result<String> deleteTransaction(@RequestParam Long id) {
        try {
            String msg = transactionService.deleteTransaction(id);
            return Result.success(msg);
        } catch (Exception e) {
            return Result.fail(e.getMessage());
        }
    }

    @GetMapping("/monthStats")
    public Result<MonthStatsDTO> getMonthStats(
            @RequestParam Long userId,
            @RequestParam String month, // 格式: 2026-06
            @RequestParam(required = false) Integer categoryId, // 非必填
            @RequestParam(defaultValue = "1") int pageNo,
            @RequestParam(defaultValue = "10") int pageSize) {
        try {
            MonthStatsDTO stats = transactionService.getMonthStatsAndBills(userId, month, categoryId, pageNo, pageSize);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.fail("获取统计失败: " + e.getMessage());
        }
    }

}
