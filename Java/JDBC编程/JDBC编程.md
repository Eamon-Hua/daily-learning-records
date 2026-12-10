# Java JDBC 编程

记于 2026.12.04

JDBC 是用 Java 操作数据库的一套接口规范（java.sql.*），各数据库厂商提供驱动实现。核心流程：加载驱动 → 获取连接 → 执行 SQL → 处理结果 → 释放资源。

## 六个基本步骤

```java
// 1. 注册驱动（JDBC 4.0 后可省略，DriverManager 会自动加载 META-INF/services）
Class.forName("com.mysql.cj.jdbc.Driver");
// 2. 获取连接
Connection conn = DriverManager.getConnection(url, user, password);
// 3. 创建执行 SQL 的对象
Statement stmt = conn.createStatement();
// 4. 执行 SQL
ResultSet rs = stmt.executeQuery("SELECT ...");
// 5. 遍历结果
while (rs.next()) { rs.getInt("id"); rs.getString("name"); }
// 6. 关闭资源（倒序：ResultSet → Statement → Connection）
rs.close(); stmt.close(); conn.close();
```

MySQL 8 的 url 需带时区：`jdbc:mysql://localhost:3306/db?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true`。

## 核心对象

- **DriverManager**：管理驱动，按 url 匹配驱动并返回 Connection。
- **Connection**：一个数据库连接，事务也挂在它上面。
- **Statement / PreparedStatement / CallableStatement**：执行 SQL。Statement 拼接 SQL；PreparedStatement 预编译、参数用 `?` 占位；CallableStatement 调用存储过程。
- **ResultSet**：查询结果集，游标初始在第一行之前，`next()` 下移一行并返回是否还有数据。

## Statement 与 PreparedStatement

PreparedStatement 两点优势：

1. **防 SQL 注入**：参数用 `?` 占位，值不参与 SQL 编译，输入 `' OR '1'='1` 只当普通字符串处理。Statement 用字符串拼接则有注入风险。
2. **预编译 + 缓存执行计划**：SQL 结构固定，数据库可缓存执行计划；批量执行同结构 SQL 效率更高。

```java
PreparedStatement ps = conn.prepareStatement("SELECT * FROM user WHERE name=? AND pwd=?");
ps.setString(1, name);   // 下标从 1 开始
ps.setString(2, pwd);
ResultSet rs = ps.executeQuery();
```

## 事务控制

Connection 默认自动提交（每执行一条 SQL 立即提交）。手动事务：

```java
conn.setAutoCommit(false);
try {
    // 多条 SQL
    ps1.executeUpdate();
    ps2.executeUpdate();
    conn.commit();
} catch (Exception e) {
    conn.rollback();       // 全部回滚
    throw e;
} finally {
    conn.setAutoCommit(true);
}
```

保存点：`Savepoint sp = conn.setSavepoint();` → `conn.rollback(sp);` 可回滚到指定点。

## 资源释放与连接池

Connection、Statement、ResultSet 都要关闭，否则连接泄漏。用 try-with-resources 自动关闭（实现了 AutoCloseable）：

```java
try (Connection conn = DriverManager.getConnection(url, user, pwd);
     PreparedStatement ps = conn.prepareStatement(sql)) {
    // 使用
}
```

每次创建 Connection 开销大（TCP 握手 + 认证），生产用数据库连接池（DataSource）：程序启动时建好一批连接复用，用完归还而非关闭。常见实现有 Druid、HikariCP（SpringBoot 默认）。取连接用 `dataSource.getConnection()`，底层连接由池管理，调用 close() 实际是归还。
