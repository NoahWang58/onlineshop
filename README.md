# 在线购物网站（网络应用架构设计与开发 · 课程大作业）

- **学号**：待填写
- **姓名**：待填写
- **技术栈**：Java 17 · Jakarta Servlet 6.1 · JSP + JSTL 3.0 · JDBC + HikariCP · MySQL 8 · Tomcat 11 · Maven

> 前后端不分离的 MVC 单体应用：Servlet 负责控制，Service 负责业务与事务，DAO 负责 SQL，JSP 负责渲染。

## 目录说明

```
shop/
├─ sql/
│  ├─ schema.sql          # 建库建表（product）
│  └─ data.sql            # 商品演示数据（8 条）
├─ src/main/java/com/example/shop/
│  ├─ controller/         # Servlet：接收请求、调 DAO/Service、转发视图
│  ├─ dao/                # JDBC 数据访问，全部 PreparedStatement
│  ├─ model/              # 实体类，与数据库表对应
│  ├─ service/            # 业务规则与事务（P4 起使用）
│  └─ util/               # DBUtil：HikariCP 连接池
├─ src/main/resources/
│  ├─ db.properties.example  # 数据库配置模板（提交到 Git）
│  └─ db.properties          # 真实账号密码（已在 .gitignore 中，不提交）
├─ src/main/webapp/
│  ├─ WEB-INF/
│  │  ├─ web.xml          # Jakarta EE 6.0 部署描述符
│  │  └─ views/           # JSP 视图（不能通过 URL 直接访问）
│  └─ index.jsp           # 首页，转发到 /products
└─ pom.xml                # war 打包
```

## 本地启动

1. **准备数据库**（MySQL 8，服务已启动）：

   ```bash
   mysql -uroot -p < sql/schema.sql
   mysql -uroot -p < sql/data.sql
   ```

2. **配置数据库连接**：复制 `src/main/resources/db.properties.example` 为同目录下的 `db.properties`，填写自己的用户名和密码。

   > `db.properties` 已被 `.gitignore` 排除，不会提交到 GitHub。
   > 服务器部署时也可以把配置放到项目外，用 JVM 参数指定：`-Dshop.db.config=/opt/shop/db.properties`。

3. **构建**：

   ```bash
   mvn clean package
   ```

4. **部署**：把 `target/shop.war` 放进 Tomcat 11 的 `webapps/`，或在 IDEA 里配置 Tomcat，Application context 设为 `/shop`。

5. **访问**：

   - 商品列表：<http://localhost:8080/shop/products>
   - 商品详情：<http://localhost:8080/shop/product?id=1>
   - 首页：<http://localhost:8080/shop/>

## 测试账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 顾客 | 待 P2 创建 | 待 P2 创建 |
| 管理员 | 待 P2 创建 | 待 P2 创建 |

## 开发进度

- [x] **P0** 骨架 + 商品列表（SQL / Model / DAO / Servlet / JSP）
- [x] **P1** 商品详情 + 搜索 + 分页
- [ ] P2 用户注册 / 登录 / 注销 + 权限
- [ ] P3 购物车
- [ ] P4 下单 + 模拟支付 + 邮件
- [ ] P5 我的订单
- [ ] P6 后台商品管理
- [ ] P7 后台订单管理
- [ ] P8 销售统计报表
- [ ] P8.5 客户管理 + 浏览/购买日志
- [ ] P9 安全加固 + 部署
