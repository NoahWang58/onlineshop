package com.example.shop.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * 密码哈希工具：PBKDF2-HMAC-SHA256 + 随机盐。
 * 本模块使用AI辅助编程
 *
 * <p>不引入第三方库，直接使用 JDK 自带的 SecretKeyFactory。
 * 存储格式：{@code pbkdf2$迭代次数$盐(Base64)$哈希(Base64)}，
 * 盐每个用户独立，即使两个人密码相同，库里的哈希也不同。</p>
 *
 * <p>校验时使用 {@link MessageDigest#isEqual} 做常量时间比较，避免时序攻击。</p>
 */
public final class PasswordUtil {

    /** 哈希前缀，用于识别存储格式。 */
    private static final String PREFIX = "pbkdf2";
    /** 使用的算法。 */
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    /** 迭代次数，越高越难暴力破解，但登录也越慢。 */
    private static final int ITERATIONS = 120_000;
    /** 盐的字节数。 */
    private static final int SALT_BYTES = 16;
    /** 输出哈希的位数。 */
    private static final int KEY_BITS = 256;

    /** 密码学安全的随机数生成器，用于生成盐。 */
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 工具类不需要实例化。
     */
    private PasswordUtil() {
    }

    /**
     * 生成密码哈希，每次调用都会生成新的随机盐。
     *
     * @param rawPassword 明文密码
     * @return 形如 pbkdf2$120000$盐$哈希 的字符串
     */
    public static String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        // 1. 生成本次专用的随机盐
        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);
        // 2. 计算 PBKDF2 哈希
        byte[] hash = pbkdf2(rawPassword.toCharArray(), salt, ITERATIONS, KEY_BITS);
        // 3. 拼成可存储的字符串
        return PREFIX + "$" + ITERATIONS + "$" + base64(salt) + "$" + base64(hash);
    }

    /**
     * 校验明文密码与库中存储的哈希是否匹配。
     *
     * @param rawPassword 用户输入的明文密码
     * @param storedHash  数据库里存的哈希串
     * @return 匹配返回 true；格式不对或密码错误返回 false
     */
    public static boolean matches(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null) {
            return false;
        }
        // 拆出前缀、迭代次数、盐和哈希
        String[] parts = storedHash.split("\\$");
        if (parts.length != 4 || !PREFIX.equals(parts[0])) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parts[1]);
            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expected = Base64.getDecoder().decode(parts[3]);
            // 用同样的盐和迭代次数再算一遍
            byte[] actual = pbkdf2(rawPassword.toCharArray(), salt, iterations, expected.length * 8);
            // 常量时间比较，避免根据比较耗时猜哈希
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException e) {
            // Base64 或数字格式损坏，视为不匹配
            return false;
        }
    }

    /**
     * 执行 PBKDF2 计算。
     *
     * @param password  密码字符数组
     * @param salt      盐
     * @param iterations 迭代次数
     * @param keyBits   输出位数
     */
    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyBits) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
        try {
            return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("当前 JDK 不支持 " + ALGORITHM, e);
        } finally {
            // 及时清空 spec 中保存的密码副本
            spec.clearPassword();
        }
    }

    /**
     * 把字节数组编码为 Base64 字符串。
     */
    private static String base64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }
}
