# Java Spring：事务传播行为、隔离级别与事务同步机制

记于 2026.12.21

## 事务传播行为

`@Transactional(propagation = ...)` 定义当前方法加入或创建事务的方式，共 7 种：

| 传播行为 | 含义 |
|---|---|
| REQUIRED（默认） | 当前有事务则加入，没有则新建 |
| SUPPORTS | 有事务则加入，没有则以非事务执行 |
| MANDATORY | 必须在已有事务中运行，否则抛 IllegalTransactionStateException |
| REQUIRES_NEW | 挂起当前事务，新建独立事务，新事务提交/回滚后再恢复外层 |
| NOT_SUPPORTED | 挂起当前事务，以非事务执行 |
| NEVER | 必须在无事务环境中运行，否则抛异常 |
| NESTED | 当前有事务则在嵌套事务（savepoint）中执行，外层回滚会连带回滚；无事务则等价 REQUIRED |

- REQUIRES_NEW 与 NESTED 的区别：前者是两个独立事务，内层提交后外层回滚不影响内层；后者共用一个物理事务，通过保存点回滚，外层回滚会撤销内层。
- 挂起通过 `TransactionSynchronizationManager` 解绑当前线程的 DataSourceTransactionObject 与连接，恢复时重新绑定。

## 事务隔离级别

`@Transactional(isolation = ...)` 对应 JDBC 的 5 个常量：

| 隔离级别 | 脏读 | 不可重复读 | 幻读 |
|---|---|---|---|
| DEFAULT | 由数据库决定（MySQL InnoDB 为 REPEATABLE_READ） | - | - |
| READ_UNCOMMITTED | 可能 | 可能 | 可能 |
| READ_COMMITTED | 不可能 | 可能 | 可能 |
| REPEATABLE_READ | 不可能 | 不可能 | InnoDB 下由临键锁抑制 |
| SERIALIZABLE | 不可能 | 不可能 | 不可能，读写均加锁 |

- 隔离级别仅对新建事务生效；加入已有事务时以已有事务的隔离级别为准。
- InnoDB 在 REPEATABLE_READ 下用 MVCC 保证一致性读、用临键锁保证当前读不出现幻读。

## @Transactional 常用属性

- `value` / `transactionManager`：指定事务管理器，多数据源时必需。
- `readOnly = true`：提示虚拟机仓储只读优化，MySQL 下连接设为只读，禁止写操作。
- `timeout`：事务超时秒数，超时回滚。
- `rollbackFor` / `noRollbackFor`：指定回滚异常类型；默认只对 RuntimeException 与 Error 回滚，受检异常不回滚。

## 事务失效场景

- 同类内部方法自调用绕过代理，注解不生效；需经代理对象调用或拆到另一个 Bean。
- 方法非 public（JDK 动态代理只代理接口方法，CGLIB 不拦截 final/private/static）。
- 异常被 try-catch 吞掉未抛出，或抛出受检异常但未配置 `rollbackFor = Exception.class`。
- 类未交给 Spring 容器管理，或数据库引擎不支持事务（MyISAM、MEMORY）。
- 多线程环境中，事务上下文绑定在 ThreadLocal，子线程不会继承父线程事务。

## 事务同步与连接绑定

- `TransactionSynchronizationManager` 以 ThreadLocal 保存 `resources`（DataSource -> ConnectionHolder）与 `synchronizations`（回调列表）。
- `DataSourceTransactionManager.doBegin` 获取连接、关闭自动提交、绑定资源；`doCleanupAfterCompletion` 解除绑定并归还连接。
- MyBatis 的 `SqlSessionUtils.getSqlSession` 从同一资源键取连接，因此 Service 层事务内的多次 Mapper 调用复用同一物理连接。
- `TransactionSynchronizationManager.registerSynchronization` 可在提交前/提交后执行回调，适用于事务提交后再发消息。
