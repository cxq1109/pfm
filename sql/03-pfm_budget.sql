-- 预算服务数据库
CREATE DATABASE IF NOT EXISTS pfm_budget DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pfm_budget;

CREATE TABLE IF NOT EXISTS t_budget (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id       BIGINT       NOT NULL                COMMENT '用户ID',
    category_id   INT          NOT NULL                COMMENT '分类ID',
    budget_amount DECIMAL(18,2) NOT NULL DEFAULT 0.00  COMMENT '月度预算总额',
    current_spent DECIMAL(18,2) NOT NULL DEFAULT 0.00  COMMENT '当月已消费金额',
    month         VARCHAR(7)   NOT NULL                COMMENT '预算月份（格式：2026-06）',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_category_month (user_id, category_id, month),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预算表';
