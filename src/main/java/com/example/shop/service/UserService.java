package com.example.shop.service;

import com.example.shop.dao.UserDao;
import com.example.shop.exception.ValidationException;
import com.example.shop.model.User;
import com.example.shop.util.PasswordUtil;

import java.sql.SQLException;
import java.util.regex.Pattern;

/**
 * 用户业务逻辑：注册校验、密码哈希、登录验证。
 *
 * <p>Servlet 只负责取参数和转发视图，所有规则判断都集中在这里。</p>
 */
public class UserService {

    /** 用户名规则：3-20 位字母、数字或下划线。 */
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,20}$");
    /** 邮箱规则：粗校验，只要求“非空@非空.非空”。 */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    /** 密码最小长度。 */
    private static final int PASSWORD_MIN = 6;
    /** 密码最大长度。 */
    private static final int PASSWORD_MAX = 32;
    /** 新用户默认支付密码（模拟支付用，课程演示账号统一为 123456）。 */
    private static final String DEFAULT_PAY_PASSWORD = "123456";

    private final UserDao userDao = new UserDao();

    /**
     * 注册新用户。
     *
     * <p>依次校验：用户名格式 → 邮箱格式 → 密码长度 → 两次密码一致 → 用户名未被占用；
     * 全部通过后生成 PBKDF2 哈希并写库。</p>
     *
     * @return 写入数据库后的用户（含自增 id）
     * @throws ValidationException 输入不合法或用户名已存在，message 可直接展示给用户
     */
    public User register(String username, String email, String password, String confirmPassword)
            throws SQLException, ValidationException {
        // 统一 trim，避免“ abc” 和 “abc” 被当成两个用户名
        String name = username == null ? "" : username.trim();
        String mail = email == null ? "" : email.trim();

        // 1. 用户名格式
        if (!USERNAME_PATTERN.matcher(name).matches()) {
            throw new ValidationException("用户名需为 3-20 位字母、数字或下划线");
        }
        // 2. 邮箱格式
        if (!EMAIL_PATTERN.matcher(mail).matches()) {
            throw new ValidationException("请输入正确的邮箱地址");
        }
        // 3. 密码长度
        if (password == null || password.length() < PASSWORD_MIN || password.length() > PASSWORD_MAX) {
            throw new ValidationException("密码长度需为 " + PASSWORD_MIN + "-" + PASSWORD_MAX + " 位");
        }
        // 4. 两次输入一致
        if (!password.equals(confirmPassword)) {
            throw new ValidationException("两次输入的密码不一致");
        }
        // 5. 用户名查重（数据库还有唯一索引兜底）
        if (userDao.existsByUsername(name)) {
            throw new ValidationException("用户名已被占用，请换一个");
        }

        User user = new User();
        user.setUsername(name);
        user.setEmail(mail);
        // 只存哈希，不存明文
        user.setPasswordHash(PasswordUtil.hash(password));
        // 模拟支付的支付密码统一初始化为 123456，同样只存哈希
        user.setPayPasswordHash(PasswordUtil.hash(DEFAULT_PAY_PASSWORD));
        user.setRole("CUSTOMER");
        user.setStatus(1);
        userDao.insert(user);
        return user;
    }

    /**
     * 登录校验。
     *
     * <p>用户名不存在、密码错误、账号被禁用都返回 null，调用方统一提示“用户名或密码错误”，
     * 避免暴露“这个用户名存在”。</p>
     *
     * @return 校验通过的用户，失败返回 null
     */
    public User login(String username, String password) throws SQLException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userDao.findByUsername(username.trim());
        // 用户不存在或已禁用，直接失败
        if (user == null || user.getStatus() != 1) {
            return null;
        }
        // 校验 PBKDF2 哈希
        return PasswordUtil.matches(password, user.getPasswordHash()) ? user : null;
    }
}
