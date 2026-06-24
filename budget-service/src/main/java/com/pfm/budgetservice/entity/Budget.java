package com.pfm.budgetservice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_budget") // 对应 MySQL 中的表名
public class Budget {

    @TableId(type = IdType.AUTO) // 指定主键自增策略
    private Long id;

    private Long userId;        // 用户ID

    private Integer categoryId; // 分类ID（例如：1-餐饮）

    private BigDecimal budgetAmount; // 月度预算总额

    private BigDecimal currentSpent; // 当月已消费金额

    private String month;       // 预算月份（格式：2026-06）

    private LocalDateTime createTime; // 创建时间

    private LocalDateTime updateTime; // 更新时间
}
