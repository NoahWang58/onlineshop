package com.example.shop.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 邮件日志实体，对应数据库 email_log 表。
 *
 * <p>站内“我的邮箱”页面直接展示这些记录，用来模拟真实邮箱的收件箱。</p>
 */
public class EmailLog {

    /** 时间展示格式。 */
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /** 日志 ID。 */
    private Long id;
    /** 关联订单 ID，可为空。 */
    private Long orderId;
    /** 收件人邮箱。 */
    private String toEmail;
    /** 邮件主题。 */
    private String subject;
    /** 邮件正文。 */
    private String content;
    /** 保存状态：目前只有 SAVED（已保存到站内邮箱）。 */
    private String status;
    /** 失败原因（预留字段，当前不真实发送，一般为空）。 */
    private String errorMsg;
    /** 发送时间。 */
    private LocalDateTime createdAt;

    /**
     * 获取状态的中文名称，供页面显示。
     */
    public String getStatusLabel() {
        if ("SAVED".equals(status)) {
            return "已保存";
        }
        return status == null ? "" : status;
    }

    /**
     * 获取格式化的发送时间。
     */
    public String getCreatedAtText() {
        return createdAt == null ? "" : createdAt.format(TIME_FORMAT);
    }

    /**
     * 获取日志 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置日志 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取关联订单 ID。
     */
    public Long getOrderId() {
        return orderId;
    }

    /**
     * 设置关联订单 ID。
     */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /**
     * 获取收件人邮箱。
     */
    public String getToEmail() {
        return toEmail;
    }

    /**
     * 设置收件人邮箱。
     */
    public void setToEmail(String toEmail) {
        this.toEmail = toEmail;
    }

    /**
     * 获取邮件主题。
     */
    public String getSubject() {
        return subject;
    }

    /**
     * 设置邮件主题。
     */
    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * 获取邮件正文。
     */
    public String getContent() {
        return content;
    }

    /**
     * 设置邮件正文。
     */
    public void setContent(String content) {
        this.content = content;
    }

    /**
     * 获取发送状态。
     */
    public String getStatus() {
        return status;
    }

    /**
     * 设置发送状态。
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * 获取失败原因。
     */
    public String getErrorMsg() {
        return errorMsg;
    }

    /**
     * 设置失败原因。
     */
    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    /**
     * 获取发送时间。
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * 设置发送时间。
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
