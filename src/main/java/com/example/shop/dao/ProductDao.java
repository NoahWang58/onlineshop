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
 * 商品数据访问对象。
 *
 * <p>约定：所有 SQL 必须用 PreparedStatement，禁止字符串拼接。</p>
 */
public class ProductDao {

    private static final String COLUMNS = "SELECT id, name, price, stock FROM product";
    private static final String KEYWORD_CONDITION = " WHERE name LIKE ?";

    /**
     * 按关键词模糊查询，分页返回。
     *
     * @param keyword 关键词，为空时查询全部
     * @param offset  起始行（从 0 开始）
     * @param size    每页条数
     */
    public List<Product> search(String keyword, int offset, int size) throws SQLException {
        boolean hasKeyword = hasText(keyword);
        // 只有带关键词时才拼 WHERE；LIMIT/OFFSET 用占位符，参数由 setInt 绑定，
        // 不存在把用户输入拼进 SQL 的问题
        String sql = COLUMNS + (hasKeyword ? KEYWORD_CONDITION : "") + " ORDER BY id LIMIT ? OFFSET ?";

        List<Product> products = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int index = 1;
            if (hasKeyword) {
                // LIKE '%关键词%'：模糊匹配商品名，% 由 Java 侧拼好再作为参数传入
                ps.setString(index++, likeValue(keyword));
            }
            ps.setInt(index++, size);
            ps.setInt(index, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapRow(rs));
                }
            }
        }
        return products;
    }

    /**
     * 统计符合关键词的商品总数，用于计算总页数。
     */
    public long count(String keyword) throws SQLException {
        boolean hasKeyword = hasText(keyword);
        String sql = "SELECT COUNT(*) FROM product" + (hasKeyword ? KEYWORD_CONDITION : "");

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasKeyword) {
                ps.setString(1, likeValue(keyword));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        }
    }

    /**
     * 按主键查询，找不到返回 null。
     */
    public Product findById(long id) throws SQLException {
        String sql = COLUMNS + " WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setStock(rs.getInt("stock"));
        return product;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * 拼接 LIKE 的通配符。暂时不做转义，关键词中的 % 会被当作通配符，
     * 对课设场景可以接受；后续如需严格匹配可在这里转义 \ % _。
     */
    private String likeValue(String keyword) {
        return "%" + keyword.trim() + "%";
    }
}
