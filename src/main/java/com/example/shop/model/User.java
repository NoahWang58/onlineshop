package com.example.shop.model;

import java.time.LocalDateTime;

/**
 * 用户实体，对应数据库 user 表。
 *
 * <p>注意：passwordHash 只在登录校验时使用，绝不能出现在页面或日志里。</p>
 */
public class User {

    /** 用户 ID，对应 user.id。 */
    private Long id;
    /** 登录名，对应 user.username（唯一）。 */
    private String username;
    /** 密码哈希，对应 user.password_hash，格式为 pbkdf2$迭代次数$盐$哈希。 */
    private String passwordHash;
    /** 支付密码哈希，对应 user.pay_password_hash（模拟支付时校验）。 */
    private String payPasswordHash;
    /** 邮箱，对应 user.email。 */
    private String email;
    /** 角色，CUSTOMER 或 ADMIN，对应 user.role。 */
    private String role;
    /** 状态：1 正常，0 禁用，对应 user.status。 */
    private int status;
    /** 注册时间，对应 user.created_at。 */
    private LocalDateTime createdAt;

    /**
     * 是否为管理员。
     *
     * <p>JSP 中用 ${sessionScope.user.admin} 调用，等价于 isAdmin()。</p>
     */
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    /**
     * 获取用户 ID。
     */
    public Long getId() {
        return id;
    }

    /**
     * 设置用户 ID。
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取登录名。
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置登录名。
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取密码哈希。
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * 设置密码哈希（注册时由 PasswordUtil.hash 生成）。
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * 获取支付密码哈希。
     */
    public String getPayPasswordHash() {
        return payPasswordHash;
    }

    /**
     * 设置支付密码哈希。
     */
    public void setPayPasswordHash(String payPasswordHash) {
        this.payPasswordHash = payPasswordHash;
    }

    /**
     * 获取邮箱。
     */
    public String getEmail() {
        return email;
    }

    /**
     * 设置邮箱。
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * 获取角色。
     */
    public String getRole() {
        return role;
    }

    /**
     * 设置角色。
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * 获取状态。
     */
    public int getStatus() {
        return status;
    }

    /**
     * 设置状态。
     */
    public void setStatus(int status) {
        this.status = status;
    }

    /**
     * 获取注册时间。
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * 设置注册时间。
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
