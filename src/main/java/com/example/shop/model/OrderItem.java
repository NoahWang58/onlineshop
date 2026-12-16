package com.example.shop.model;

import java.math.BigDecimal;

/**
 * 订单明细实体，对应数据库 order_item 表。
 *
 * <p>商品名和单价是下单时的快照，之后商品改价不会影响历史订单。</p>
 */
public class OrderItem {

    /** 明细 ID，对应 order_item.id。 */
    private Long id;
    /** 所属订单 ID。 */
    private Long orderId;
    /** 商品 ID。 */
    private Long productId;
    /** 商品名称快照。 */
    private String productName;
    /** 成交单价快照。 */
    private BigDecimal price;
    /** 购买数量。 */
    private int quantity;
    /** 小计（单价 × 数量）。 */
    private BigDecimal subtotal;

    /**
     * 获取明细 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置明细 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取所属订单 ID。
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置所属订单 ID。
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * 获取商品 ID。
     */
    public Long getProductId() {
        return productId;
    }

    /**
     * 设置商品 ID。
     */
    public void setProductId(Long productId) {
        this.productId = productId;
    }

    /**
     * 获取商品名称快照。
     */
    public String getProductName() {
        return productName;
    }

    /**
     * 设置商品名称快照。
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * 获取成交单价快照。
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * 设置成交单价快照。
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * 获取购买数量。
     */
    public int getQuantity() {
        return quantity;
    }

    /**
     * 设置购买数量。
     */
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * 获取小计。
     */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /**
     * 设置小计。
     */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}
