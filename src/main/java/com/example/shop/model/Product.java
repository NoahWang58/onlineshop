package com.example.shop.model;

import java.math.BigDecimal;

/**
 * 商品实体，对应数据库 product 表。
 *
 * <p>字段与表结构一一对应，JSP 通过 getter 用 EL 取值，因此不要用 public 字段或 record。</p>
 */
public class Product {

    private Long id;
    private String name;
    private BigDecimal price;
    private int stock;

    public Product() {
    }

    public Product(Long id, String name, BigDecimal price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price + ", stock=" + stock + '}';
    }
}
