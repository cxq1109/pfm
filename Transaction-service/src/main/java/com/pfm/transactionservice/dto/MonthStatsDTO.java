package com.pfm.transactionservice.dto;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pfm.transactionservice.Entity.Transaction;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MonthStatsDTO {
    private BigDecimal totalIncome = BigDecimal.ZERO;  // 当月总收入
    private BigDecimal totalExpense = BigDecimal.ZERO; // 当月总支出
    private Page<Transaction> billPage;                // 当月分页账单数据
}
