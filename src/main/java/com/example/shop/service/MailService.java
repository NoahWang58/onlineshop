package com.example.shop.service;

import com.example.shop.dao.EmailLogDao;
import com.example.shop.model.EmailLog;
import com.example.shop.model.Order;
import com.example.shop.model.OrderItem;

import java.sql.SQLException;
import java.util.List;

/**
 * 站内模拟邮件服务。
 *
 * <p>本实验不接入真实 SMTP：订单确认邮件不实际发送，而是把主题、正文、收件人、时间保存到
 * email_log 表，由“我的邮箱”页面展示，模拟收件箱。</p>
 */
public class MailService {

    private final EmailLogDao emailLogDao = new EmailLogDao();

    /**
     * 保存订单确认邮件（不真实发送）。
     *
     * @param order   已支付的订单
     * @param items   订单明细
     * @param toEmail 收件人邮箱
     */
    public void sendOrderConfirmation(Order order, List<OrderItem> items, String toEmail) {
        String subject = "【在线商城】订单确认 " + order.getOrderNo();
        String content = buildContent(order, items);
        try {
            // 状态固定为 SAVED：表示已保存到站内邮箱
            emailLogDao.insert(order.getId(), toEmail, subject, content, "SAVED", null);
        } catch (SQLException e) {
            // 邮件保存失败不影响支付结果，只打印到控制台
            System.out.println("保存站内邮件失败：" + e.getMessage());
        }
    }

    /**
     * 查询某订单最新的一封邮件，用于支付成功后的提示弹窗。
     *
     * @param orderId 订单 ID
     * @param toEmail 收件人邮箱
     * @return 邮件记录，没有则返回 null
     */
    public EmailLog findLatestEmail(long orderId, String toEmail) throws SQLException {
        return emailLogDao.findLatestByOrder(orderId, toEmail);
    }

    /**
     * 拼装订单确认邮件的正文。
     */
    private String buildContent(Order order, List<OrderItem> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("您好：\n\n");
        sb.append("您的订单已支付成功，感谢您的购买。\n\n");
        sb.append("订单号：").append(order.getOrderNo()).append("\n");
        sb.append("订单金额：¥").append(order.getTotalAmount()).append("\n");
        sb.append("收货人：").append(order.getReceiverName()).append(" ").append(order.getReceiverPhone()).append("\n");
        sb.append("收货地址：").append(order.getReceiverAddress()).append("\n");
        sb.append("商品清单：\n");
        for (OrderItem item : items) {
            sb.append("  - ").append(item.getProductName())
                    .append(" × ").append(item.getQuantity())
                    .append("　¥").append(item.getSubtotal()).append("\n");
        }
        sb.append("\n本邮件由系统自动生成，保存在站内邮箱中。\n");
        return sb.toString();
    }
}
