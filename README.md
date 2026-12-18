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
│  ├─ data.sql            # 商品演示数据（20 条）
│  ├─ user.sql         # P2：user 表 + 种子账号（增量脚本）
│  ├─ cart.sql         # P3：购物车表（增量脚本）
│  ├─ order.sql        # P4：orders / order_item / email_log（增量脚本）
│  └─ pay_password.sql # 支付密码字段 + 默认支付密码 123456
├─ src/main/java/com/example/shop/
│  ├─ servlet/            # Servlet：接收请求、调 Service/DAO、转发视图
│  ├─ dao/                # JDBC 数据访问，全部 PreparedStatement
│  ├─ model/              # 实体类，与数据库表对应
│  ├─ service/            # 业务规则与校验
│  ├─ filter/             # 登录校验等过滤器
│  ├─ exception/          # 业务异常
│  └─ util/               # DBUtil、PageResult、PasswordUtil
├─ src/main/resources/
│  ├─ db.properties.example   # 数据库配置模板（提交到 Git）
│  └─ db.properties           # 真实账号密码（已在 .gitignore 中，不提交）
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
   mysql -uroot -p < sql/user.sql
   mysql -uroot -p < sql/cart.sql
   mysql -uroot -p < sql/order.sql
   mysql -uroot -p < sql/pay_password.sql
   ```

2. **配置数据库连接**：复制 `src/main/resources/db.properties.example` 为同目录下的 `db.properties`，填写自己的用户名和密码。

   > `db.properties` 已被 `.gitignore` 排除，不会提交到 GitHub。
   > 服务器部署时也可以把配置放到项目外，用 JVM 参数指定：`-Dshop.db.config=/opt/shop/db.properties`。

   本实验不接入真实 SMTP：支付成功后订单确认邮件保存在站内邮箱（`email_log` 表），从导航栏“我的邮箱”查看。

3. **构建**：

   ```bash
   mvn clean package
   ```

4. **部署**：把 `target/shop.war` 放进 Tomcat 11 的 `webapps/`，或在 IDEA 里配置 Tomcat，Application context 设为 `/shop`。

5. **访问**：

   - 商品列表：<http://localhost:8080/shop/products>
   - 商品详情：<http://localhost:8080/shop/product?id=1>
   - 登录：<http://localhost:8080/shop/login>
   - 注册：<http://localhost:8080/shop/register>
   - 购物车：<http://localhost:8080/shop/cart>（需登录）
   - 结算：<http://localhost:8080/shop/checkout>（需登录）
   - 支付：<http://localhost:8080/shop/order/pay?orderNo=订单号>（需登录）
   - 我的邮箱：<http://localhost:8080/shop/mail>（需登录，站内模拟邮箱）
   - 我的订单：<http://localhost:8080/shop/orders>（需登录，可筛选状态）
   - 首页：<http://localhost:8080/shop/>

## 测试账号

| 角色 | 用户名 | 密码 | 说明 |
|---|---|---|---|
| 顾客 | `customer` | `demo123` | 由 `sql/user.sql` 初始化 |
| 管理员 | `admin` | `admin123` | 后台功能在 P6 接入 |

> 密码使用 PBKDF2-HMAC-SHA256（12 万次迭代 + 随机盐）存储，数据库里没有明文。
>
> **支付密码**：所有账号默认 `123456`（同样以 PBKDF2 哈希存储），用于模拟支付弹窗的验证。

## 开发进度

- [x] **P0** 骨架 + 商品列表（SQL / Model / DAO / Servlet / JSP）
- [x] **P1** 商品详情 + 搜索 + 分页
- [x] **P2** 用户注册 / 登录 / 注销 + 权限
- [x] **P3** 购物车
- [x] **P4** 下单 + 模拟支付 + 邮件
- [x] **P5** 我的订单
- [ ] P6 后台商品管理
- [ ] P7 后台订单管理
- [ ] P8 销售统计报表
- [ ] P8.5 客户管理 + 浏览/购买日志
- [ ] P9 安全加固 + 部署
