package com.example.shop.model;

/**
 * 订单状态常量与中文名称。
 *
 * <p>状态流转：PENDING(待付款) → PAID(已付款) → SHIPPED(已发货) → COMPLETED(已完成)；
 * PENDING 可以取消为 CANCELLED。数据库里存英文常量，页面显示中文。</p>
 */
public final class OrderStatus {

    /** 待付款。 */
    public static final String PENDING = "PENDING";
    /** 已付款。 */
    public static final String PAID = "PAID";
    /** 已发货。 */
    public static final String SHIPPED = "SHIPPED";
    /** 已完成（确认收货）。 */
    public static final String COMPLETED = "COMPLETED";
    /** 已取消。 */
    public static final String CANCELLED = "CANCELLED";

    /**
     * 工具常量类，不允许实例化。
     */
    private OrderStatus() {
    }

    /**
     * 把英文状态转换为页面显示的中文名称。
     *
     * @param status 数据库中的状态值
     * @return 中文名称；未知状态原样返回，避免页面空白
     */
    public static String label(String status) {
        if (PENDING.equals(status)) {
            return "待付款";
        }
        if (PAID.equals(status)) {
            return "已付款";
        }
        if (SHIPPED.equals(status)) {
            return "已发货";
        }
        if (COMPLETED.equals(status)) {
            return "已完成";
        }
        if (CANCELLED.equals(status)) {
            return "已取消";
        }
        return status == null ? "" : status;
    }
}
