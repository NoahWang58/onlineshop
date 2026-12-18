package com.example.shop.dao;

import com.example.shop.model.User;
import com.example.shop.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 用户数据访问对象。
 *
 * <p>只做 SQL 与结果集映射；密码哈希的生成和校验在 Service / PasswordUtil 中完成。</p>
 */
public class UserDao {

    /** 查询列前缀，避免重复写字段列表。 */
    private static final String COLUMNS =
            "SELECT id, username, password_hash, pay_password_hash, email, role, status, created_at FROM `user`";

    /**
     * 按用户名查询用户。
     *
     * @param username 登录名
     * @return 用户对象，找不到返回 null
     */
    public User findByUsername(String username) throws SQLException {
        String sql = COLUMNS + " WHERE username = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 判断用户名是否已存在，注册时用于查重。
     *
     * <p>只查 1 条并限制 1 行，比 count(*) 更轻。</p>
     */
    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT 1 FROM `user` WHERE username = ? LIMIT 1";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * 新增用户，并把数据库生成的自增主键回填到对象上。
     *
     * @param user 已设置用户名、哈希、邮箱、角色的用户对象
     */
    public void insert(User user) throws SQLException {
        String sql = "INSERT INTO `user` (username, password_hash, pay_password_hash, email, role, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             // RETURN_GENERATED_KEYS：插入后取回自增 id
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPasswordHash());
            ps.setString(3, user.getPayPasswordHash());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getRole());
            ps.setInt(6, user.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                }
            }
        }
    }

    /**
     * 把结果集当前行映射为 User 对象。
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setPayPasswordHash(rs.getString("pay_password_hash"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getInt("status"));
        // Timestamp → LocalDateTime，避免把 java.sql 类型带到上层
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return user;
    }
}
