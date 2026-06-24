package com.pfm.accountservice.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_account") // 映射数据库表名
public class Account {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id;
    private Long userId;
    private String accountName;
    private Integer accountType; // 1-借记卡, 2-信用卡, 3-第三方支付, 4-现金
    private BigDecimal balance;
    private String currency;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
