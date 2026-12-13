package com.example.shop.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 购物车项（连表查询后的展示对象）。
 *
 * <p>除了 cart_item 自己的字段，还带上了商品的名称、单价和库存，
 * 页面可以直接渲染，不用再逐条查商品。</p>
 */
public class CartItem {

    /** 购物车项 ID，对应 cart_item.id。 */
    private Long id;
    /** 商品 ID，对应 cart_item.product_id。 */
    private Long productId;
    /** 商品名称，来自 product.name。 */
    private String productName;
    /** 商品单价，来自 product.price。 */
    private BigDecimal price;
    /** 商品库存，来自 product.stock，用于限制数量输入。 */
    private int stock;
    /** 购买数量，对应 cart_item.quantity。 */
    private int quantity;

    /**
     * 计算小计：单价 × 数量，四舍五入保留两位小数。
     *
     * <p>JSP 中用 ${item.subtotal} 调用；price 为空时返回 0，避免空指针。</p>
     */
    public BigDecimal getSubtotal() {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 获取购物车项 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置购物车项 ID。
     */
    public void setId(Long id) {
        this.id = id;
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
     * 获取商品名称。
     */
    public String getProductName() {
        return productName;
    }

    /**
     * 设置商品名称。
     */
    public void setProductName(String productName) {
        this.productName = productName;
    }

    /**
     * 获取商品单价。
     */
    public BigDecimal getPrice() {
        return price;
    }

    /**
     * 设置商品单价。
     */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /**
     * 获取商品库存。
     */
    public int getStock() {
        return stock;
    }

    /**
     * 设置商品库存。
     */
    public void setStock(int stock) {
        this.stock = stock;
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
}
