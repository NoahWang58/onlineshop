package com.example.shop.model;

import java.time.LocalDateTime;

/**
 * 用户实体，对应数据库 user 表。
 */
public class User {

    private Long id;
    private String username;
    /** PBKDF2 哈希，绝不能返回给页面。 */
    private String passwordHash;
    private String email;
    /** CUSTOMER 或 ADMIN。 */
    private String role;
    /** 1 正常，0 禁用。 */
    private int status;
    private LocalDateTime createdAt;

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
