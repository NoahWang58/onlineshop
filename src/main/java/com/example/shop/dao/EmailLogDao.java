package com.example.shop.dao;

import com.example.shop.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * 邮件发送日志的数据访问对象。
 *
 * <p>邮件发送成功、失败或未配置，都要留一条记录，方便排查和报告展示。</p>
 */
public class EmailLogDao {

    /**
     * 插入一条邮件日志。
     *
     * @param orderId   关联订单 ID，可为 null
     * @param toEmail   收件人
     * @param subject   主题
     * @param content   正文
     * @param status    SUCCESS / FAILED / SKIPPED
     * @param errorMsg  失败原因，成功时为 null
     */
    public void insert(Long orderId, String toEmail, String subject, String content,
                       String status, String errorMsg) throws SQLException {
        String sql = "INSERT INTO email_log (order_id, to_email, subject, content, status, error_msg) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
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
        }
    }
}
