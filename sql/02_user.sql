-- ============================================================
-- P2：用户表与种子账号
-- 用法：mysql -uroot -p < sql/02_user.sql
-- 说明：本脚本是增量脚本，不会删除已有商品数据
-- ============================================================

USE shop;

CREATE TABLE IF NOT EXISTS `user`
(
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username      VARCHAR(50)  NOT NULL COMMENT '登录名',
    password_hash VARCHAR(255) NOT NULL COMMENT 'PBKDF2 哈希（含盐和迭代次数）',
    email         VARCHAR(120) NOT NULL COMMENT '邮箱',
    role          VARCHAR(10)  NOT NULL DEFAULT 'CUSTOMER' COMMENT 'CUSTOMER / ADMIN',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1 正常，0 禁用',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='用户表';

-- 种子账号：
--   customer / demo123   （顾客）
--   admin    / admin123  （管理员）
-- 哈希由 PasswordUtil.hash() 生成，格式 pbkdf2$迭代次数$盐$哈希
INSERT INTO `user` (username, password_hash, email, role, status)
VALUES ('customer', 'pbkdf2$120000$kL/k/bexssFXaNM942EHIA==$8SBp0r3tLAxqply8zhi4CSpwGsr+FClKrgJN2R62pn8=',
        'customer@example.com', 'CUSTOMER', 1),
       ('admin', 'pbkdf2$120000$Wp4/ZjQdOmQbT/+xtQp4/w==$0M2pQAMW2aICvfEX4l9sf5cCmYSeHsNyEUgQ8STeUn0=',
        'admin@example.com', 'ADMIN', 1) AS new
ON DUPLICATE KEY UPDATE password_hash = new.password_hash,
                        email         = new.email,
                        role          = new.role,
                        status        = new.status;
