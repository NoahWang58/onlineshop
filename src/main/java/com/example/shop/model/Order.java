package com.example.shop.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 订单实体，对应数据库 orders 表。
 */
public class Order {

    /** 时间展示格式。 */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** 订单 ID，对应 orders.id。 */
    private Long id;
    /** 订单号，对应 orders.order_no（唯一）。 */
    private String orderNo;
    /** 下单用户 ID，对应 orders.user_id。 */
    private Long userId;
    /** 订单总额，对应 orders.total_amount。 */
    private BigDecimal totalAmount;
    /** 状态，取值见 {@link OrderStatus}。 */
    private String status;
    /** 收货人姓名。 */
    private String receiverName;
    /** 收货人电话。 */
    private String receiverPhone;
    /** 收货地址。 */
    private String receiverAddress;
    /** 买家备注。 */
    private String remark;
    /** 支付方式（模拟支付使用 MOCK）。 */
    private String payMethod;
    /** 下单时间。 */
    private LocalDateTime createdAt;
    /** 支付时间。 */
    private LocalDateTime paidAt;
    /** 发货时间。 */
    private LocalDateTime shippedAt;
    /** 确认收货时间。 */
    private LocalDateTime completedAt;
    /** 取消原因。 */
    private String cancelReason;

    /**
     * 获取状态的中文名称，供 JSP 直接显示。
     */
    public String getStatusLabel() {
        return OrderStatus.label(status);
    }

    /**
     * 获取格式化的下单时间，没有则返回空串。
     */
    public String getCreatedAtText() {
        return format(createdAt);
    }

    /**
     * 获取格式化的支付时间，没有则返回空串。
     */
    public String getPaidAtText() {
        return format(paidAt);
    }

    /**
     * 获取格式化的发货时间，没有则返回空串。
     */
    public String getShippedAtText() {
        return format(shippedAt);
    }

    /**
     * 获取格式化的完成时间，没有则返回空串。
     */
    public String getCompletedAtText() {
        return format(completedAt);
    }

    /**
     * 把 LocalDateTime 格式化为 yyyy-MM-dd HH:mm。
     */
    private String format(LocalDateTime time) {
        return time == null ? "" : time.format(TIME_FORMAT);
    }

    /**
     * 获取订单 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置订单 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取订单号。
     */
    public String getOrderNo() {
        return orderNo;
    }

    /**
     * 设置订单号。
     */
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    /**
     * 获取下单用户 ID。
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置下单用户 ID。
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取订单总额。
     */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * 设置订单总额。
     */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * 获取订单状态。
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置订单状态。
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取收货人姓名。
     */
    public String getReceiverName() {
        return receiverName;
    }

    /**
     * 设置收货人姓名。
     */
    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    /**
     * 获取收货电话。
     */
    public String getReceiverPhone() {
        return receiverPhone;
    }

    /**
     * 设置收货电话。
     */
    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    /**
     * 获取收货地址。
     */
    public String getReceiverAddress() {
        return receiverAddress;
    }

    /**
     * 设置收货地址。
     */
    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    /**
     * 获取买家备注。
     */
    public String getRemark() {
        return remark;
    }

    /**
     * 设置买家备注。
     */
    public void setRemark(String remark) {
        this.remark = remark;
    }

    /**
     * 获取支付方式。
     */
    public String getPayMethod() {
        return payMethod;
    }

    /**
     * 设置支付方式。
     */
    public void setPayMethod(String payMethod) {
        this.payMethod = payMethod;
    }

    /**
     * 获取下单时间。
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * 设置下单时间。
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * 获取支付时间。
     */
    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    /**
     * 设置支付时间。
     */
    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    /**
     * 获取发货时间。
     */
    public LocalDateTime getShippedAt() {
        return shippedAt;
    }

    /**
     * 设置发货时间。
     */
    public void setShippedAt(LocalDateTime shippedAt) {
        this.shippedAt = shippedAt;
    }

    /**
     * 获取确认收货时间。
     */
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    /**
     * 设置确认收货时间。
     */
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    /**
     * 获取取消原因。
     */
    public String getCancelReason() {
        return cancelReason;
    }

    /**
     * 设置取消原因。
     */
    public void setCancelReason(String cancelReason) {
        this.cancelReason = cancelReason;
    }
}
