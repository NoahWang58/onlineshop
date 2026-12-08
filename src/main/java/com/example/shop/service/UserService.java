package com.example.shop.service;

import com.example.shop.dao.UserDao;
import com.example.shop.exception.ValidationException;
import com.example.shop.model.User;
import com.example.shop.util.PasswordUtil;

import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * 用户业务逻辑：注册校验、密码哈希、登录验证。
 */
public class UserService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final int PASSWORD_MIN = 6;
    private static final int PASSWORD_MAX = 32;

    private final UserDao userDao = new UserDao();

    /**
     * 注册新用户。
     *
     * @throws ValidationException 输入不合法或用户名已存在（消息可直接展示给用户）
     */
    public User register(String username, String email, String password, String confirmPassword)
            throws SQLException, ValidationException {
        String name = username == null ? "" : username.trim();
        String mail = email == null ? "" : email.trim();

        if (!USERNAME_PATTERN.matcher(name).matches()) {
            throw new ValidationException("用户名需为 3-20 位字母、数字或下划线");
        }
        if (!EMAIL_PATTERN.matcher(mail).matches()) {
            throw new ValidationException("请输入正确的邮箱地址");
        }
        if (password == null || password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX) {
            throw new ValidationException("密码长度需为 " + PASSWORD_MIN + "-" + PASSWORD_MAX + " 位");
        }
        if (!password.equals(confirmPassword)) {
            throw new ValidationException("两次输入的密码不一致");
        }
        if (userDao.existsByUsername(name)) {
            throw new ValidationException("用户名已被占用，请换一个");
        }

        User user = new User();
        user.setUsername(name);
        user.setEmail(mail);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRole("CUSTOMER");
        user.setStatus(1);
        userDao.insert(user);
        return user;
    }

    /**
     * 登录校验，成功返回用户，失败返回 null。
     *
     * <p>用户名不存在和密码错误返回同样的结果，避免暴露“这个用户名存在”。</p>
     */
    public User login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDao.findByUsername(username.trim());
        if (user == null || user.getStatus() != 1) {
            return null;
        }
        return PasswordUtil.matches(password, user.getPasswordHash()) ? user : null;
    }
}
