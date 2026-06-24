package com.pfm.transactionservice.Entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_category")
public class Category {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Long userId;        // 用户ID（0为系统预设）
    private String name;        // 分类名称
    private String icon;        // 图标
    private LocalDateTime createTime;
}
