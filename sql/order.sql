-- ============================================================
-- P4：订单、订单明细、邮件日志
-- 用法：mysql -uroot -p < sql/order.sql
-- 说明：增量脚本，不删除已有数据；注意表名是 orders（order 是保留字）
-- ============================================================

USE shop;

CREATE TABLE IF NOT EXISTS orders
(
    id               BIGINT         NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    order_no         VARCHAR(32)    NOT NULL COMMENT '订单号（唯一）',
    user_id          BIGINT         NOT NULL COMMENT '下单用户',
    total_amount     DECIMAL(10, 2) NOT NULL COMMENT '订单总额',
    status           VARCHAR(20)    NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/PAID/SHIPPED/COMPLETED/CANCELLED',
    receiver_name    VARCHAR(50)    NOT NULL COMMENT '收货人',
    receiver_phone   VARCHAR(20)    NOT NULL COMMENT '收货电话',
    receiver_address VARCHAR(255)   NOT NULL COMMENT '收货地址',
    remark           VARCHAR(255)   NULL COMMENT '买家备注',
    pay_method       VARCHAR(20)    NULL COMMENT '支付方式',
    created_at       DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    paid_at          DATETIME       NULL COMMENT '支付时间',
    shipped_at       DATETIME       NULL COMMENT '发货时间',
    completed_at     DATETIME       NULL COMMENT '确认收货时间',
    cancel_reason    VARCHAR(255)   NULL COMMENT '取消原因',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_created (user_id, created_at),
    KEY idx_status (status),
    CONSTRAINT fk_order_user FOREIGN KEY (user_id) REFERENCES `user` (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='订单表';

CREATE TABLE IF NOT EXISTS order_item
(
    id           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '明细ID',
    order_id     BIGINT         NOT NULL COMMENT '所属订单',
    product_id   BIGINT         NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100)   NOT NULL COMMENT '商品名称快照',
    price        DECIMAL(10, 2) NOT NULL COMMENT '成交单价快照',
    quantity     INT            NOT NULL COMMENT '购买数量',
    subtotal     DECIMAL(10, 2) NOT NULL COMMENT '小计',
    PRIMARY KEY (id),
    KEY idx_order (order_id),
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='订单明细表';

CREATE TABLE IF NOT EXISTS email_log
(
    id        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    order_id  BIGINT       NULL COMMENT '关联订单',
    to_email  VARCHAR(120) NOT NULL COMMENT '收件人',
    subject   VARCHAR(200) NOT NULL COMMENT '邮件主题',
    content   TEXT         NULL COMMENT '邮件正文',
    status    VARCHAR(20)  NOT NULL COMMENT 'SUCCESS/FAILED/SKIPPED',
    error_msg VARCHAR(500) NULL COMMENT '失败原因',
    created_at DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (id),
    KEY idx_order (order_id),
    CONSTRAINT fk_email_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE SET NULL
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci COMMENT ='邮件发送日志';
