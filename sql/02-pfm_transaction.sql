-- 记账服务数据库
CREATE DATABASE IF NOT EXISTS pfm_transaction DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pfm_transaction;

CREATE TABLE IF NOT EXISTS t_transaction (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id          BIGINT       NOT NULL                COMMENT '用户ID',
    account_id       BIGINT       NOT NULL                COMMENT '账户ID',
    category_id      INT          NOT NULL                COMMENT '分类ID',
    amount           DECIMAL(18,2) NOT NULL                COMMENT '金额（支出为负，收入为正）',
    type             INT          NOT NULL DEFAULT 1      COMMENT '类型：1-支出 2-收入',
    description      VARCHAR(255) DEFAULT ''              COMMENT '备注描述',
    transaction_time DATETIME     NOT NULL                COMMENT '交易时间',
    create_time      DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id),
    INDEX idx_account_id (account_id),
    INDEX idx_category_id (category_id),
    INDEX idx_transaction_time (transaction_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易流水表';

CREATE TABLE IF NOT EXISTS t_category (
    id          INT          NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT       NOT NULL DEFAULT 0      COMMENT '用户ID（0为系统预设分类）',
    name        VARCHAR(32)  NOT NULL                COMMENT '分类名称',
    icon        VARCHAR(64)  DEFAULT ''              COMMENT '图标',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易分类表';

-- 预设分类数据
INSERT INTO t_category (id, user_id, name, icon) VALUES
(1, 0, '餐饮', 'food'),
(2, 0, '交通', 'transport'),
(3, 0, '购物', 'shopping'),
(4, 0, '住房', 'housing'),
(5, 0, '娱乐', 'entertainment'),
(6, 0, '医疗', 'medical'),
(7, 0, '教育', 'education'),
(8, 0, '其他', 'other');
