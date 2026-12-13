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

    private Long id;
    private Long productId;
    private String productName;
    private BigDecimal price;
    private int stock;
    private int quantity;

    /**
     * 小计 = 单价 × 数量，保留两位小数。
     */
    public BigDecimal getSubtotal() {
        if (price == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
