-- 账户服务数据库
CREATE DATABASE IF NOT EXISTS pfm_account DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pfm_account;

CREATE TABLE IF NOT EXISTS t_account (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL                COMMENT '用户ID',
    account_name VARCHAR(64) NOT NULL                COMMENT '账户名称',
    account_type INT         NOT NULL DEFAULT 1      COMMENT '账户类型：1-借记卡 2-信用卡 3-第三方支付 4-现金',
    balance     DECIMAL(18,2) NOT NULL DEFAULT 0.00  COMMENT '余额',
    currency    VARCHAR(8)   NOT NULL DEFAULT 'CNY'  COMMENT '币种',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户表';
