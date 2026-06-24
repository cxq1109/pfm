package com.pfm.transactionservice.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_transaction")
public class Transaction {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long accountId;
    private Integer categoryId;
    private BigDecimal amount;
    private Integer type; // 1-支出, 2-收入
    private String description;
    private LocalDateTime transactionTime;
    private LocalDateTime createTime;
}
