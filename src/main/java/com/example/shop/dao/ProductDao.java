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
 * <p>只负责执行 SQL 和映射结果集，不包含业务判断；所有 SQL 都使用 PreparedStatement，
 * 禁止把用户输入拼进 SQL 文本。</p>
 */
public class ProductDao {

    /** 查询列前缀，避免每个方法重复写字段列表。 */
    private static final String COLUMNS = "SELECT id, name, price, stock FROM product";
    /** 关键词过滤条件，配合 LIKE 占位符使用。 */
    private static final String KEYWORD_CONDITION = " WHERE name LIKE ?";

    /**
     * 按关键词模糊查询，分页返回。
     *
     * @param keyword 关键词，为空时查询全部
     * @param offset  起始行（从 0 开始）
     * @param size    每页条数
     * @return 当前页商品列表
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
                // LIKE '%关键词%'：通配符由 Java 侧拼好，再作为参数传入
                ps.setString(index++, likeValue(keyword));
            }
            // 先绑每页条数，再绑偏移量，顺序必须和 SQL 中的 ? 一致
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
     *
     * @param keyword 关键词，为空时统计全部
     * @return 记录数
     */
    public long count(String keyword) throws SQLException {
        boolean hasKeyword = hasText(keyword);
        // 与 search 使用同一套过滤条件，保证“总数”和“当前页数据”口径一致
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
     * 按主键查询商品详情。
     *
     * @param id 商品 ID
     * @return 商品对象，找不到返回 null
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

    /**
     * 把结果集当前行映射为 Product 对象。
     */
    private Product mapRow(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getLong("id"));
        product.setName(rs.getString("name"));
        // 金额用 getBigDecimal，保留 DECIMAL 的精度
        product.setPrice(rs.getBigDecimal("price"));
        product.setStock(rs.getInt("stock"));
        return product;
    }

    /**
     * 判断字符串是否有内容（null、空串、纯空格都算没有）。
     */
    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * 生成 LIKE 的通配符参数。
     *
     * <p>暂不转义关键词中的 % 和 _，课设场景可以接受；如需严格匹配可在这里转义。</p>
     */
    private String likeValue(String keyword) {
        return "%" + keyword.trim() + "%";
    }
}
