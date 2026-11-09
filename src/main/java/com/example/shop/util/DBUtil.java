package com.example.shop.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;

public class DBUtil {
    private static final HikariDataSource DS;

    static {
        HikariConfig config = new HikariConfig();
        // 连接 shop 数据库
        config.setJdbcUrl("jdbc:mysql://127.0.0.1:3306/shop?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true");
        config.setUsername("root");          // 你的数据库用户名
        config.setPassword("Noah.060508");  // <--- 必须改成你自己的密码

        DS = new HikariDataSource(config);
    }

    // 获取连接的方法
    public static Connection getConnection() throws Exception {
        return DS.getConnection();
    }

    // 测试入口
    public static void main(String[] args) {
        try {
            Connection conn = getConnection();
            System.out.println("✅ 数据库连接成功！连接对象信息：" + conn);
            conn.close();
        } catch (Exception e) {
            System.out.println("❌ 数据库连接失败，请检查密码或 MySQL 服务！");
            e.printStackTrace();
        }
    }
}