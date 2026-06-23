-- 用户服务数据库
CREATE DATABASE IF NOT EXISTS pfm_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pfm_user;

CREATE TABLE IF NOT EXISTS t_user (
    id       BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键',
    username VARCHAR(64) NOT NULL                COMMENT '用户名',
    password VARCHAR(255) NOT NULL               COMMENT '密码（BCrypt加密）',
    nickname VARCHAR(64) DEFAULT ''              COMMENT '昵称',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';
