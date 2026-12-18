-- ============================================================
-- 支付密码（模拟支付用）
-- 用法：mysql -uroot -p < sql/pay_password.sql
-- 说明：增量脚本，只需执行一次；为已有用户设置默认支付密码 123456
-- ============================================================

USE shop;

ALTER TABLE `user`
    ADD COLUMN pay_password_hash VARCHAR(255) NULL COMMENT '支付密码哈希（模拟支付验证用）' AFTER password_hash;

-- 默认支付密码：123456（PBKDF2 哈希）
UPDATE `user`
SET pay_password_hash = 'pbkdf2$120000$IIzTefRxaJ3K2PGxYBcJbQ==$1GLS2fuE4DZ08FPpyY5+j8uJVVAjBq6tsh5wxoNYCJE='
WHERE pay_password_hash IS NULL;
