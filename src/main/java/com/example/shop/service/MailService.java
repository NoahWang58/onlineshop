package com.example.shop.service;

import com.example.shop.dao.EmailLogDao;
import com.example.shop.model.Order;
import com.example.shop.model.OrderItem;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;

/**
 * 邮件服务：订单确认邮件。
 *
 * <p>配置来自 mail.properties（类路径）或 -Dshop.mail.config 指定的外部文件。
 * 发送结果会写入 email_log 表：SUCCESS 成功、FAILED 失败、SKIPPED 未配置。</p>
 *
 * <p>发送失败不会影响下单/支付，只记录日志，避免因邮箱服务不可用导致业务流程中断。</p>
 */
public class MailService {

    /** 类路径下的邮件配置文件名。 */
    private static final String CONFIG_NAME = "mail.properties";
    /** 指定外部邮件配置的 JVM 参数名。 */
    private static final String EXTERNAL_CONFIG_PROPERTY = "shop.mail.config";

    private final EmailLogDao emailLogDao = new EmailLogDao();

    /**
     * 发送订单确认邮件。
     *
     * @param order   已支付的订单
     * @param items   订单明细
     * @param toEmail 收件人邮箱
     */
    public void sendOrderConfirmation(Order order, List<OrderItem> items, String toEmail) {
        String subject = "【在线商城】订单确认 " + order.getOrderNo();
        String content = buildContent(order, items);
        send(order.getId(), toEmail, subject, content);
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
        sb.append("\n本邮件由系统自动发送，请勿回复。\n");
        return sb.toString();
    }

    /**
     * 执行发送并记录日志。
     *
     * @param orderId 订单 ID，可为 null
     * @param toEmail 收件人
     * @param subject 主题
     * @param content 正文
     */
    private void send(Long orderId, String toEmail, String subject, String content) {
        Properties props = loadMailProperties();

        // 1. 没有配置文件：记录 SKIPPED，不抛异常
        if (props == null) {
            saveLog(orderId, toEmail, subject, content, "SKIPPED", "未配置 mail.properties");
            return;
        }

        try {
            // 2. 构造 JavaMail 会话与邮件
            final String username = props.getProperty("mail.smtp.username");
            final String password = props.getProperty("mail.smtp.password");

            Properties mailProps = new Properties();
            mailProps.put("mail.smtp.host", required(props, "mail.smtp.host"));
            mailProps.put("mail.smtp.port", props.getProperty("mail.smtp.port", "25"));
            mailProps.put("mail.smtp.auth", props.getProperty("mail.smtp.auth", "true"));
            mailProps.put("mail.smtp.ssl.enable", props.getProperty("mail.smtp.ssl", "false"));
            mailProps.put("mail.smtp.starttls.enable", props.getProperty("mail.smtp.starttls", "false"));
            // 设置超时，避免 SMTP 卡住导致请求长时间无响应
            mailProps.put("mail.smtp.connectiontimeout", "10000");
            mailProps.put("mail.smtp.timeout", "10000");
            mailProps.put("mail.smtp.writetimeout", "10000");

            Session session = Session.getInstance(mailProps, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(username, password);
                }
            });

            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(props.getProperty("mail.from", username)));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
            message.setSubject(subject, "UTF-8");
            message.setText(content, "UTF-8");

            // 3. 发送
            Transport.send(message);
            saveLog(orderId, toEmail, subject, content, "SUCCESS", null);
        } catch (MessagingException | RuntimeException e) {
            // 4. 发送失败：记录失败原因，不影响业务流程
            saveLog(orderId, toEmail, subject, content, "FAILED", truncate(e.getMessage()));
        }
    }

    /**
     * 读取邮件配置；找不到文件返回 null。
     *
     * <p>优先级：-Dshop.mail.config 指定的外部文件 → 类路径下的 mail.properties。</p>
     */
    private Properties loadMailProperties() {
        Properties props = new Properties();

        // 1) 外部文件
        String external = System.getProperty(EXTERNAL_CONFIG_PROPERTY);
        if (external != null && !external.isBlank()) {
            Path path = Paths.get(external);
            try (InputStream in = Files.newInputStream(path)) {
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                return props;
            } catch (IOException e) {
                return null;
            }
        }

        // 2) 类路径
        try (InputStream in = MailService.class.getClassLoader().getResourceAsStream(CONFIG_NAME)) {
            if (in == null) {
                return null;
            }
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return props;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 取必填配置项；缺失时抛异常，会被 send 捕获并记录为 FAILED。
     */
    private String required(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("mail.properties 缺少必填配置项：" + key);
        }
        return value.trim();
    }

    /**
     * 写邮件日志；写日志失败只打印到控制台，不再往外抛，避免影响订单流程。
     */
    private void saveLog(Long orderId, String toEmail, String subject, String content,
                         String status, String errorMsg) {
        try {
            emailLogDao.insert(orderId, toEmail, subject, content, status, errorMsg);
        } catch (Exception e) {
            System.out.println("写入 email_log 失败：" + e.getMessage());
        }
    }

    /**
     * 截断过长的错误信息，避免超出 email_log.error_msg 字段长度。
     */
    private String truncate(String message) {
        if (message == null) {
            return null;
        }
        return message.length() > 400 ? message.substring(0, 400) : message;
    }
}
