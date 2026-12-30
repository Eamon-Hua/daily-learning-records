# Java MyBatis：插件拦截机制与 SQL 执行链路

记于 2026.12.22

## SQL 执行链路

- `SqlSession` -> `Executor`（Simple/Reuse/Batch）-> `StatementHandler`（路由到 PreparedStatementHandler / CallableStatementHandler / RoutingStatementHandler）-> `ParameterHandler` -> `ResultSetHandler`。
- `Executor` 负责一级缓存、事务提交与批处理；`BaseExecutor` 的 `query` 先查 localCache，未命中再调用 `doQuery` 创建 StatementHandler。
- `StatementHandler` 通过 `BoundSql` 取得已解析的 SQL 与参数映射，`prepare` 创建 JDBC Statement 并设置 fetchSize/timeout。
- `ParameterHandler.setParameters` 按 `#{}` 的参数映射调用 `TypeHandler` 设置占位符值；`ResultSetHandler.handleResultSets` 按 ResultMap 映射出 Java 对象。
- `${}` 在 XML 解析阶段做字符串直接替换，不经过参数映射；`#{}` 转成 `?` 并安全设值。

## 插件机制

`@Intercepts` 声明要拦截的方法签名：

```java
@Intercepts({
  @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class MyPlugin implements Interceptor {
    public Object intercept(Invocation invocation) throws Throwable { ... }
    public Object plugin(Object target) { return Plugin.wrap(target, this); }
}
```

- `Plugin.wrap` 用 JDK 动态代理包装目标对象，调用时匹配 `@Signature` 的 type/method/args，匹配则进入 `intercept`，否则直接 `invocation.proceed()`。
- 可拦截的四大对象：`Executor`、`ParameterHandler`、`ResultSetHandler`、`StatementHandler`。
- 多个插件按配置顺序层层代理，形成责任链：后配置的插件在外层，先执行。
- `MetaObject` / `MetaClass` 提供反射读写私有字段的能力，常用于取 `Delegate` 中的 `BoundSql` 并改写 SQL。

## 分页插件原理

- 拦截 `StatementHandler.prepare` 或 `Executor.query`，从 `BoundSql.getSql()` 取得原始 SQL。
- 解析 SQL 并去除 `ORDER BY` 之外的 `LIMIT`，追加 `LIMIT ?, ?` 并追加两个参数映射（offset、limit）。
- 另发一条 `SELECT COUNT(*)` 查询统计总数，构造 `Page` 对象返回。
- 改写需注意 SQL 末尾分号、UNION 语句、子查询中的 LIMIT、以及参数映射列表与占位符顺序一致。

## 使用边界

- 插件会作用在全局所有对应对象上，改写逻辑必须幂等，避免重复追加 LIMIT。
- 修改 `BoundSql` 需同步维护 `parameterMappings`，否则参数错位。
- 拦截器内异常会中断 SQL 执行，日志与耗时统计应放在 finally 之外谨慎处理。
