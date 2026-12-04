-- ============================================================
-- 在线购物网站 - 数据库初始化脚本（P0）
-- 用法：mysql -uroot -p < sql/schema.sql
-- 注意：会删除并重建 product 表，表内旧数据会丢失
-- ============================================================

CREATE DATABASE IF NOT EXISTS shop
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE shop;

DROP TABLE IF EXISTS product;

CREATE TABLE product
(
    id    BIGINT         NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    name  VARCHAR(100)   NOT NULL COMMENT '商品名称',
    price DECIMAL(10, 2) NOT NULL COMMENT '单价（元）',
    stock INT            NOT NULL DEFAULT 0 COMMENT '库存数量',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='商品表';
