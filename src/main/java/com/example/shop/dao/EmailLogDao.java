package com.example.shop.dao;

import com.example.shop.model.EmailLog;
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
 * 邮件发送日志的数据访问对象。
 *
 * <p>邮件保存后都会留一条记录；站内“我的邮箱”页面读取这些记录。</p>
 */
public class EmailLogDao {

    /** 查询列前缀。 */
    private static final String COLUMNS =
            "SELECT id, order_id, to_email, subject, content, status, error_msg, created_at FROM email_log";

    /**
     * 插入一条邮件日志，并返回自增主键。
     *
     * @param orderId  关联订单 ID，可为 null
     * @param toEmail  收件人
     * @param subject  主题
     * @param content  正文
     * @param status   保存状态，目前固定为 SAVED
     * @param errorMsg 失败原因，正常为 null
     * @return 新记录 ID
     */
    public long insert(Long orderId, String toEmail, String subject, String content,
                       String status, String errorMsg) throws SQLException {
        String sql = "INSERT INTO email_log (order_id, to_email, subject, content, status, error_msg) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (orderId == null) {
                ps.setNull(1, java.sql.Types.BIGINT);
            } else {
                ps.setLong(1, orderId);
            }
            ps.setString(2, toEmail);
            ps.setString(3, subject);
            ps.setString(4, content);
            ps.setString(5, status);
            ps.setString(6, errorMsg);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getLong(1) : 0L;
            }
        }
    }

    /**
     * 查询某个邮箱收到的全部邮件，按时间倒序。
     */
    public List<EmailLog> findByToEmail(String toEmail) throws SQLException {
        String sql = COLUMNS + " WHERE to_email = ? ORDER BY id DESC";
        List<EmailLog> emails = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, toEmail);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    emails.add(mapRow(rs));
                }
            }
        }
        return emails;
    }

    /**
     * 按主键查询某邮箱的一封邮件，用于邮件详情和越权校验。
     *
     * @return 邮件记录，不存在或不属于该邮箱返回 null
     */
    public EmailLog findByIdAndEmail(long id, String toEmail) throws SQLException {
        String sql = COLUMNS + " WHERE id = ? AND to_email = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.setString(2, toEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 查询某订单最新的一封发给指定邮箱的邮件，用于支付成功后的提示弹窗。
     */
    public EmailLog findLatestByOrder(long orderId, String toEmail) throws SQLException {
        String sql = COLUMNS + " WHERE order_id = ? AND to_email = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            ps.setString(2, toEmail);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 把结果集当前行映射为 EmailLog 对象。
     */
    private EmailLog mapRow(ResultSet rs) throws SQLException {
        EmailLog email = new EmailLog();
        email.setId(rs.getLong("id"));
        long orderId = rs.getLong("order_id");
        email.setOrderId(rs.wasNull() ? null : orderId);
        email.setToEmail(rs.getString("to_email"));
        email.setSubject(rs.getString("subject"));
        email.setContent(rs.getString("content"));
        email.setStatus(rs.getString("status"));
        email.setErrorMsg(rs.getString("error_msg"));
        Timestamp ts = rs.getTimestamp("created_at");
        email.setCreatedAt(ts == null ? null : ts.toLocalDateTime());
        return email;
    }
}
