package com.example.shop.dao;

import com.example.shop.model.Order;
import com.example.shop.model.OrderItem;
import com.example.shop.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单数据访问对象。
 *
 * <p>下单、扣库存、写明细这几个步骤属于同一个事务，所以相关方法都接收外部传入的
 * Connection，由 Service 统一提交或回滚；查询类方法自己取连接。</p>
 */
public class OrderDao {

    /** 订单查询列。 */
    private static final String COLUMNS =
            "SELECT id, order_no, user_id, total_amount, status, receiver_name, receiver_phone, "
                    + "receiver_address, remark, pay_method, created_at, paid_at, shipped_at, "
                    + "completed_at, cancel_reason FROM orders";

    /**
     * 插入订单，并把自增主键回填到对象上。
     *
     * @param conn  事务连接
     * @param order 订单对象（orderNo、userId、金额、状态、收货信息、创建时间需已设置）
     */
    public void insert(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO orders (order_no, user_id, total_amount, status, receiver_name, "
                + "receiver_phone, receiver_address, remark, pay_method, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getOrderNo());
            ps.setLong(2, order.getUserId());
            ps.setBigDecimal(3, order.getTotalAmount());
            ps.setString(4, order.getStatus());
            ps.setString(5, order.getReceiverName());
            ps.setString(6, order.getReceiverPhone());
            ps.setString(7, order.getReceiverAddress());
            ps.setString(8, order.getRemark());
            ps.setString(9, order.getPayMethod());
            ps.setTimestamp(10, Timestamp.valueOf(order.getCreatedAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setId(keys.getLong(1));
                }
            }
        }
    }

    /**
     * 插入订单明细（商品名和单价是下单时的快照）。
     */
    public void insertItem(Connection conn, OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_item (order_id, product_id, product_name, price, quantity, subtotal) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.getOrderId());
            ps.setLong(2, item.getProductId());
            ps.setString(3, item.getProductName());
            ps.setBigDecimal(4, item.getPrice());
            ps.setInt(5, item.getQuantity());
            ps.setBigDecimal(6, item.getSubtotal());
            ps.executeUpdate();
        }
    }

    /**
     * 扣减库存，采用“条件更新”防止超卖。
     *
     * <p>SQL 里带 stock &gt;= ? 条件，只有库存足够时才会更新成功；
     * 返回 0 表示库存不足，调用方需要回滚整个事务。</p>
     *
     * @return 受影响行数：1 扣减成功，0 库存不足
     */
    public int deductStock(Connection conn, long productId, int quantity) throws SQLException {
        String sql = "UPDATE product SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, productId);
            ps.setInt(3, quantity);
            return ps.executeUpdate();
        }
    }

    /**
     * 按订单号查询某用户的订单。
     *
     * @return 订单对象，不存在或不属于该用户返回 null
     */
    public Order findByOrderNo(long userId, String orderNo) throws SQLException {
        String sql = COLUMNS + " WHERE order_no = ? AND user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderNo);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 按订单 ID 查询某用户的订单（P5 订单详情会用到）。
     */
    public Order findById(long userId, long orderId) throws SQLException {
        String sql = COLUMNS + " WHERE id = ? AND user_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setLong(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 标记订单已支付。
     *
     * <p>用条件更新（WHERE status = 'PENDING'）保证并发下不会重复支付；
     * 返回 false 说明订单状态已经变化。</p>
     *
     * @return 是否更新成功
     */
    public boolean markPaid(long userId, String orderNo, String payMethod) throws SQLException {
        String sql = "UPDATE orders SET status = 'PAID', paid_at = NOW(), pay_method = ? "
                + "WHERE order_no = ? AND user_id = ? AND status = 'PENDING'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payMethod);
            ps.setString(2, orderNo);
            ps.setLong(3, userId);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * 查询某订单的全部明细。
     */
    public List<OrderItem> findItems(long orderId) throws SQLException {
        String sql = "SELECT id, order_id, product_id, product_name, price, quantity, subtotal "
                + "FROM order_item WHERE order_id = ? ORDER BY id";
        List<OrderItem> items = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapItem(rs));
                }
            }
        }
        return items;
    }

    /**
     * 把订单结果集当前行映射为 Order 对象。
     */
    private Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setOrderNo(rs.getString("order_no"));
        order.setUserId(rs.getLong("user_id"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));
        order.setReceiverName(rs.getString("receiver_name"));
        order.setReceiverPhone(rs.getString("receiver_phone"));
        order.setReceiverAddress(rs.getString("receiver_address"));
        order.setRemark(rs.getString("remark"));
        order.setPayMethod(rs.getString("pay_method"));
        order.setCreatedAt(toTime(rs.getTimestamp("created_at")));
        order.setPaidAt(toTime(rs.getTimestamp("paid_at")));
        order.setShippedAt(toTime(rs.getTimestamp("shipped_at")));
        order.setCompletedAt(toTime(rs.getTimestamp("completed_at")));
        order.setCancelReason(rs.getString("cancel_reason"));
        return order;
    }

    /**
     * 把订单明细结果集当前行映射为 OrderItem 对象。
     */
    private OrderItem mapItem(ResultSet rs) throws SQLException {
        OrderItem item = new OrderItem();
        item.setId(rs.getLong("id"));
        item.setOrderId(rs.getLong("order_id"));
        item.setProductId(rs.getLong("product_id"));
        item.setProductName(rs.getString("product_name"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setQuantity(rs.getInt("quantity"));
        item.setSubtotal(rs.getBigDecimal("subtotal"));
        return item;
    }

    /**
     * Timestamp 转 LocalDateTime，null 安全。
     */
    private LocalDateTime toTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
