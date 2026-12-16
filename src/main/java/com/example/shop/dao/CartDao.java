package com.example.shop.dao;

import com.example.shop.model.CartItem;
import com.example.shop.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 购物车数据访问对象。
 *
 * <p>列表查询直接 JOIN product，一次取回名称、单价和库存，避免 N+1 查询。</p>
 */
public class CartDao {

    /** 购物车 + 商品信息的连表查询。 */
    private static final String LIST_SQL =
            "SELECT c.id, c.product_id, p.name, p.price, p.stock, c.quantity "
                    + "FROM cart_item c JOIN product p ON c.product_id = p.id "
                    + "WHERE c.user_id = ? ORDER BY c.id";

    /**
     * 查询某用户的购物车，按加入顺序返回。
     *
     * @param userId 用户 ID
     * @return 购物车项列表，可能为空
     */
    public List<CartItem> findByUser(long userId) throws SQLException {
        try (Connection conn = DBUtil.getConnection()) {
            return findByUser(conn, userId);
        }
    }

    /**
     * 在指定连接上查询购物车（下单事务内使用，保证读到的是同一事务的数据）。
     *
     * @param conn   事务连接
     * @param userId 用户 ID
     * @return 购物车项列表
     */
    public List<CartItem> findByUser(Connection conn, long userId) throws SQLException {
        List<CartItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(LIST_SQL)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        }
        return items;
    }

    /**
     * 清空某用户的购物车（下单成功后调用，与建单在同一个事务中）。
     */
    public void deleteByUser(Connection conn, long userId) throws SQLException {
        String sql = "DELETE FROM cart_item WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        }
    }

    /**
     * 查询某用户购物车里的某个商品，用于判断是新增还是累加。
     *
     * @return 购物车项，不存在返回 null
     */
    public CartItem findByUserAndProduct(long userId, long productId) throws SQLException {
        String sql = "SELECT c.id, c.product_id, p.name, p.price, p.stock, c.quantity "
                + "FROM cart_item c JOIN product p ON c.product_id = p.id "
                + "WHERE c.user_id = ? AND c.product_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 加入购物车（调用方已确认该商品不在购物车中）。
     */
    public void insert(long userId, long productId, int quantity) throws SQLException {
        String sql = "INSERT INTO cart_item (user_id, product_id, quantity) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            ps.executeUpdate();
        }
    }

    /**
     * 修改某用户购物车中某商品的数量。
     */
    public void updateQuantity(long userId, long productId, int quantity) throws SQLException {
        String sql = "UPDATE cart_item SET quantity = ? WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, userId);
            ps.setLong(3, productId);
            ps.executeUpdate();
        }
    }

    /**
     * 从购物车移除某个商品。
     */
    public void delete(long userId, long productId) throws SQLException {
        String sql = "DELETE FROM cart_item WHERE user_id = ? AND product_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, productId);
            ps.executeUpdate();
        }
    }

    /**
     * 统计购物车商品总件数（数量求和），用于导航栏角标。
     *
     * <p>COALESCE 保证购物车为空时返回 0 而不是 NULL。</p>
     */
    public int countQuantity(long userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM cart_item WHERE user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * 把结果集当前行映射为 CartItem 对象。
     */
    private CartItem mapRow(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setId(rs.getLong("id"));
        item.setProductId(rs.getLong("product_id"));
        item.setProductName(rs.getString("name"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setStock(rs.getInt("stock"));
        item.setQuantity(rs.getInt("quantity"));
        return item;
    }
}
