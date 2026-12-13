-- ============================================================
-- P3：购物车表
-- 用法：mysql -uroot -p < sql/cart.sql
-- 说明：增量脚本，不删除已有数据；同一用户同一商品只保留一行
-- ============================================================

USE shop;

CREATE TABLE IF NOT EXISTS cart_item
(
    id         BIGINT   NOT NULL AUTO_INCREMENT COMMENT '购物车项ID',
    user_id    BIGINT   NOT NULL COMMENT '用户ID',
    product_id BIGINT   NOT NULL COMMENT '商品ID',
    quantity   INT      NOT NULL DEFAULT 1 COMMENT '数量',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id),
    KEY idx_user (user_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES `user` (id) ON DELETE CASCADE,
    CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='购物车表';
