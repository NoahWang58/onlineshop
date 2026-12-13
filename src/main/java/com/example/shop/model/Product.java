package com.example.shop.model;

import java.math.BigDecimal;

/**
 * 商品实体，对应数据库 product 表。
 *
 * <p>字段与表结构一一对应；JSP 通过 getter 用 EL 取值（如 ${p.name} 调用 getName()），
 * 因此这里提供标准 getter/setter，而不是 public 字段。</p>
 */
public class Product {

    /** 商品 ID，对应 product.id。 */
    private Long id;
    /** 商品名称，对应 product.name。 */
    private String name;
    /** 单价，对应 product.price（DECIMAL 用 BigDecimal 承接，避免浮点误差）。 */
    private BigDecimal price;
    /** 库存数量，对应 product.stock。 */
    private int stock;

    /**
     * 无参构造，供 DAO 逐字段赋值使用。
     */
    public Product() {
    }

    /**
     * 全参构造，便于测试或手工创建对象。
     *
     * @param id    商品 ID
     * @param name  商品名称
     * @param price 单价
     * @param stock 库存
     */
    public Product(Long id, String name, BigDecimal price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    /**
     * 获取商品 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置商品 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取商品名称。
     */
    public String getName() {
        return name;
    }

    /**
     * 设置商品名称。
     */
    public void setName(String name) {
        this.name = name;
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
     * 获取库存数量。
     */
    public int getStock() {
        return stock;
    }

    /**
     * 设置库存数量。
     */
    public void setStock(int stock) {
        this.stock = stock;
    }

    /**
     * 输出商品的关键字段，便于日志和调试。
     */
    @Override
    public String toString() {
        return "Product{id=" + id + ", name='" + name + "', price=" + price + ", stock=" + stock + '}';
    }
}
