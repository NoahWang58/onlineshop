package com.example.shop.dao;

import com.example.shop.model.Product;
import com.example.shop.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品数据访问对象（P0 只做列表查询）。
 *
 * <p>约定：所有 SQL 必须用 PreparedStatement，禁止字符串拼接。</p>
 */
public class ProductDao {

    private static final String FIND_ALL_SQL =
            "SELECT id, name, price, stock FROM product ORDER BY id";

    /**
     * 查询全部商品，按 id 升序。
     */
    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(mapRow(rs));
            }
        }
        return products;
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStock(rs.getInt("stock"));
        return product;
    }
}
