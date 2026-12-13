package com.example.shop.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接池工具类。
 *
 * <p>连接参数从 {@code db.properties} 读取，优先级：</p>
 * <ol>
 *   <li>JVM 参数 {@code -Dshop.db.config=/path/db.properties}（部署时用，配置文件放在项目外）</li>
 *   <li>类路径下的 {@code db.properties}（本地开发用，位于 src/main/resources）</li>
 * </ol>
 *
 * <p>真实的 db.properties 不进 Git，仓库里只提交 db.properties.example。</p>
 */
public final class DBUtil {

    /** 类路径下的配置文件名。 */
    private static final String CONFIG_NAME = "db.properties";
    /** 指定外部配置文件路径的 JVM 参数名。 */
    private static final String EXTERNAL_CONFIG_PROPERTY = "shop.db.config";

    /** 全局唯一的连接池，类加载时初始化一次。 */
    private static final HikariDataSource DS;

    static {
        // 1. 先读配置
        Properties props = loadProperties();

        // 2. 用配置构建 HikariCP
        HikariConfig config = new HikariConfig();
        // 显式指定驱动类：Tomcat 的 WebappClassLoader 下 DriverManager 不会自动发现 WEB-INF/lib 里的驱动
        config.setDriverClassName(props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));
        config.setJdbcUrl(required(props, "db.url"));
        config.setUsername(required(props, "db.username"));
        config.setPassword(required(props, "db.password"));

        // 3. 连接池参数，未配置时使用默认值
        config.setMaximumPoolSize(intValue(props, "db.pool.maximumPoolSize", 10));
        config.setMinimumIdle(intValue(props, "db.pool.minimumIdle", 2));
        config.setConnectionTimeout(longValue(props, "db.pool.connectionTimeoutMs", 30_000L));
        config.setPoolName("shop-pool");

        DS = new HikariDataSource(config);
    }

    /**
     * 工具类不需要实例化。
     */
    private DBUtil() {
    }

    /**
     * 从连接池借一个连接，用完必须关闭（推荐 try-with-resources）。
     *
     * @return 数据库连接
     */
    public static Connection getConnection() throws SQLException {
        return DS.getConnection();
    }

    /**
     * 应用关闭时释放连接池，由 AppContextListener 调用。
     */
    public static void shutdown() {
        if (!DS.isClosed()) {
            DS.close();
        }
    }

    /**
     * 读取数据库配置。
     *
     * <p>优先读 -Dshop.db.config 指定的外部文件，其次读类路径下的 db.properties；
     * 都找不到时抛出带提示的异常，避免启动后出现难以定位的空指针。</p>
     */
    private static Properties loadProperties() {
        Properties props = new Properties();

        // 1) 外部配置文件优先（部署时把密码放在项目外，重新打包不会覆盖）
        String external = System.getProperty(EXTERNAL_CONFIG_PROPERTY);
        if (external != null && !external.isBlank()) {
            Path path = Paths.get(external);
            try (InputStream in = Files.newInputStream(path)) {
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                return props;
            } catch (IOException e) {
                throw new IllegalStateException("无法读取外部数据库配置：" + path.toAbsolutePath(), e);
            }
        }

        // 2) 类路径下的 db.properties
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream(CONFIG_NAME)) {
            if (in == null) {
                throw new IllegalStateException(
                        "找不到 " + CONFIG_NAME + "，请复制 src/main/resources/db.properties.example 为 db.properties 并填写数据库账号");
            }
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return props;
        } catch (IOException e) {
            throw new IllegalStateException("读取 " + CONFIG_NAME + " 失败", e);
        }
    }

    /**
     * 读取必填配置项，缺失时抛出明确异常。
     */
    private static String required(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(CONFIG_NAME + " 缺少必填配置项：" + key);
        }
        return value.trim();
    }

    /**
     * 读取 int 类型配置，缺失或为空时返回默认值。
     */
    private static int intValue(Properties props, String key, int defaultValue) {
        String value = props.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : Integer.parseInt(value.trim());
    }

    /**
     * 读取 long 类型配置，缺失或为空时返回默认值。
     */
    private static long longValue(Properties props, String key, long defaultValue) {
        String value = props.getProperty(key);
        return value == null || value.isBlank() ? defaultValue : Long.parseLong(value.trim());
    }

    /**
     * 本机自测入口：直接运行 main，能打印“数据库连接成功”就说明配置没问题。
     */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("✅ 数据库连接成功：" + conn.getMetaData().getURL());
        } catch (Exception e) {
            System.out.println("❌ 数据库连接失败，请检查 db.properties");
            e.printStackTrace();
        } finally {
            shutdown();
        }
    }
}
