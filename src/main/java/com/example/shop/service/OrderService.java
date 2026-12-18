package com.example.shop.service;

import com.example.shop.dao.CartDao;
import com.example.shop.dao.OrderDao;
import com.example.shop.exception.ValidationException;
import com.example.shop.model.CartItem;
import com.example.shop.model.Order;
import com.example.shop.model.OrderItem;
import com.example.shop.model.OrderStatus;
import com.example.shop.model.User;
import com.example.shop.util.DBUtil;
import com.example.shop.util.PageResult;
import com.example.shop.util.PasswordUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单业务：下单事务、支付、查询。
 *
 * <p>下单是最关键的事务：建订单 → 写明细 → 扣库存 → 清购物车，任何一步失败全部回滚；
 * 库存用条件更新（stock &gt;= 购买数量）防止超卖。</p>
 */
public class OrderService {

    /** 订单号中的时间格式。 */
    private static final DateTimeFormatter NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderDao orderDao = new OrderDao();
    private final CartDao cartDao = new CartDao();
    private final MailService mailService = new MailService();

    /**
     * 创建订单（事务）。
     *
     * <p>金额完全由服务端按购物车中的商品重新计算，不使用前台传入的任何价格。</p>
     *
     * @param userId          下单用户
     * @param receiverName    收货人
     * @param receiverPhone   电话
     * @param receiverAddress 地址
     * @param remark          备注
     * @return 创建成功的订单（状态 PENDING）
     * @throws ValidationException 收货信息不完整、购物车为空或库存不足
     */
    public Order createOrder(long userId, String receiverName, String receiverPhone,
                             String receiverAddress, String remark) throws SQLException, ValidationException {
        // 1. 收货信息校验
        String name = receiverName == null ? "" : receiverName.trim();
        String phone = receiverPhone == null ? "" : receiverPhone.trim();
        String address = receiverAddress == null ? "" : receiverAddress.trim();
        if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
            throw new ValidationException("请填写完整的收货人、电话和地址");
        }

        try (Connection conn = DBUtil.getConnection()) {
            // 2. 关闭自动提交，开启事务
            conn.setAutoCommit(false);
            try {
                // 3. 读取购物车（同一连接，保证和后续写操作在同一事务中）
                List<CartItem> items = cartDao.findByUser(conn, userId);
                if (items.isEmpty()) {
                    throw new ValidationException("购物车为空，无法下单");
                }

                // 4. 用数据库中的单价重新计算总额
                BigDecimal total = BigDecimal.ZERO;
                for (CartItem item : items) {
                    total = total.add(item.getSubtotal());
                }

                // 5. 插入订单主表
                Order order = new Order();
                order.setOrderNo(generateOrderNo(userId));
                order.setUserId(userId);
                order.setTotalAmount(total);
                order.setStatus(OrderStatus.PENDING);
                order.setReceiverName(name);
                order.setReceiverPhone(phone);
                order.setReceiverAddress(address);
                order.setRemark(remark == null ? null : remark.trim());
                order.setCreatedAt(LocalDateTime.now());
                orderDao.insert(conn, order);

                // 6. 逐条写明细并扣库存；任一商品库存不足则抛异常，整个事务回滚
                for (CartItem item : items) {
                    int rows = orderDao.deductStock(conn, item.getProductId(), item.getQuantity());
                    if (rows == 0) {
                        throw new ValidationException("商品「" + item.getProductName() + "」库存不足");
                    }

                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrderId(order.getId());
                    orderItem.setProductId(item.getProductId());
                    // 商品名和单价做快照，后续商品改价不影响这笔订单
                    orderItem.setProductName(item.getProductName());
                    orderItem.setPrice(item.getPrice());
                    orderItem.setQuantity(item.getQuantity());
                    orderItem.setSubtotal(item.getSubtotal());
                    orderDao.insertItem(conn, orderItem);
                }

                // 7. 清空购物车
                cartDao.deleteByUser(conn, userId);

                // 8. 提交
                conn.commit();
                return order;
            } catch (SQLException | ValidationException e) {
                // 任何一步失败都回滚，保证库存不会被扣了一半
                conn.rollback();
                throw e;
            } finally {
                // 恢复自动提交，连接归还连接池时状态正常
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * 支付订单（模拟支付）。
     *
     * <p>先校验订单归属和状态，再用条件更新把 PENDING 改为 PAID；
     * 支付成功后发送订单确认邮件（邮件失败不影响支付结果）。</p>
     *
     * @param user        当前登录用户
     * @param orderNo     订单号
     * @param payMethod   支付方式（模拟支付固定 MOCK）
     * @param payPassword 支付密码（6 位数字，演示账号默认 123456）
     * @return 支付后的订单
     * @throws ValidationException 订单不存在、状态不允许支付、支付密码错误或并发重复支付
     */
    public Order pay(User user, String orderNo, String payMethod, String payPassword)
            throws SQLException, ValidationException {
        Order order = orderDao.findByOrderNo(user.getId(), orderNo);
        if (order == null) {
            throw new ValidationException("订单不存在");
        }
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw new ValidationException("当前订单状态不允许支付");
        }

        // 校验 6 位支付密码：格式不对或哈希不匹配都拒绝
        if (payPassword == null || !payPassword.matches("\\d{6}")) {
            throw new ValidationException("请输入 6 位数字支付密码");
        }
        if (!PasswordUtil.matches(payPassword, user.getPayPasswordHash())) {
            throw new ValidationException("支付密码错误");
        }

        // 条件更新：只有 PENDING 能变成 PAID，避免重复支付
        boolean updated = orderDao.markPaid(user.getId(), orderNo, payMethod);
        if (!updated) {
            throw new ValidationException("订单状态已变化，请刷新后重试");
        }

        // 同步更新内存对象，供后续展示和邮件使用
        order.setStatus(OrderStatus.PAID);
        order.setPayMethod(payMethod);
        order.setPaidAt(LocalDateTime.now());

        // 发送确认邮件：内部已捕获异常并记录 email_log，不会抛出
        List<OrderItem> items = orderDao.findItems(order.getId());
        mailService.sendOrderConfirmation(order, items, user.getEmail());
        return order;
    }

    /**
     * 查询某用户的订单（按订单号）。
     */
    public Order findOrder(long userId, String orderNo) throws SQLException {
        return orderDao.findByOrderNo(userId, orderNo);
    }

    /**
     * 查询订单明细。
     */
    public List<OrderItem> findItems(long orderId) throws SQLException {
        return orderDao.findItems(orderId);
    }

    /**
     * 分页查询当前用户的订单，可按状态筛选。
     *
     * @param status 状态，空串或非法值表示全部
     */
    public PageResult<Order> listOrders(long userId, String status, int page, int size) throws SQLException {
        String normalized = normalizeStatus(status);
        long total = orderDao.countByUser(userId, normalized);
        int totalPages = (int) ((total + size - 1) / size);
        if (totalPages > 0 && page > totalPages) {
            page = totalPages;
        }
        if (page < 1) {
            page = 1;
        }
        int offset = (page - 1) * size;
        List<Order> orders = orderDao.findByUser(userId, normalized, offset, size);
        return new PageResult<>(orders, page, size, total);
    }

    /**
     * 按订单 ID 查询当前用户的订单，查不到返回 null（防止越权）。
     */
    public Order findOrderById(long userId, long orderId) throws SQLException {
        return orderDao.findById(userId, orderId);
    }

    /**
     * 取消订单（事务）：订单改为 CANCELLED，并把订单明细中的库存加回商品表。
     *
     * <p>只有待付款（PENDING）订单可以取消；取消后再次取消会被拒绝。</p>
     */
    public void cancelOrder(long userId, long orderId, String reason)
            throws SQLException, ValidationException {
        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Order order = orderDao.findById(conn, userId, orderId);
                if (order == null) {
                    throw new ValidationException("订单不存在");
                }
                if (!OrderStatus.PENDING.equals(order.getStatus())) {
                    throw new ValidationException("只有待付款的订单可以取消");
                }
                // 条件更新：只有仍是 PENDING 才更新成功，避免并发重复取消
                int rows = orderDao.cancel(conn, userId, orderId, reason);
                if (rows == 0) {
                    throw new ValidationException("订单状态已变化，请刷新后重试");
                }
                // 把订单明细中的数量加回库存
                List<OrderItem> items = orderDao.findItems(conn, orderId);
                for (OrderItem item : items) {
                    orderDao.restoreStock(conn, item.getProductId(), item.getQuantity());
                }
                conn.commit();
            } catch (SQLException | ValidationException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * 确认收货：只有已发货（SHIPPED）的订单可以改为 COMPLETED。
     */
    public void confirmReceipt(long userId, long orderId) throws SQLException, ValidationException {
        Order order = orderDao.findById(userId, orderId);
        if (order == null) {
            throw new ValidationException("订单不存在");
        }
        if (!OrderStatus.SHIPPED.equals(order.getStatus())) {
            throw new ValidationException("只有已发货的订单可以确认收货");
        }
        if (!orderDao.confirmReceipt(userId, orderId)) {
            throw new ValidationException("订单状态已变化，请刷新后重试");
        }
    }

    /**
     * 校验状态筛选参数，非法值按“全部”处理。
     */
    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return "";
        }
        String value = status.trim();
        if (OrderStatus.PENDING.equals(value) || OrderStatus.PAID.equals(value)
                || OrderStatus.SHIPPED.equals(value) || OrderStatus.COMPLETED.equals(value)
                || OrderStatus.CANCELLED.equals(value)) {
            return value;
        }
        return "";
    }

    /**
     * 生成订单号：时间 + 用户 ID + 三位随机数。
     *
     * <p>时间保证大致有序，随机数降低同一秒内重复的概率；数据库唯一索引兜底。</p>
     */
    private String generateOrderNo(long userId) {
        String time = LocalDateTime.now().format(NO_FORMAT);
        int random = ThreadLocalRandom.current().nextInt(100, 1000);
        return time + userId + random;
    }
}
