# Java 求职准备：简历项目包装与常见面试知识点梳理

记于 2026.12.18

## 简历项目表达

采用 STAR 结构描述项目经历：

- **Situation（背景）**：系统用途、业务规模（用户量、日调用量、数据量）、技术栈版本。
- **Task（职责）**：本人负责的模块与边界，不把团队成果笼统写成个人成果。
- **Action（技术动作）**：具体设计与实现——用了什么组件、解决什么矛盾、关键配置与代码路径。
- **Result（结果）**：可量化指标（响应时间从 X ms 降到 Y ms、QPS 提升、慢 SQL 消除、故障率下降），指标需能解释来源。

写法对比：

- 泛写：负责实验室管理系统的开发与维护。
- 具体：负责检验结果查询模块，针对千万级结果表的深分页与大范围检索，设计 `(lab_dept, create_time)` 联合索引并改游标分页，接口 P95 从 1800ms 降至 120ms；用 @Transactional 保证结果录入与状态更新的原子性。

项目技术点要能串起原理：例如写了缓存就要讲得清穿透/击穿/雪崩与过期策略；写了线程池就要讲得清七大参数与拒绝场景；写了事务就要讲得清隔离级别与 MVCC。

## Java 面试高频知识点

| 分类 | 高频题 |
|---|---|
| Java 基础 | == 与 equals、hashCode 与 equals 契约、String/StringBuilder/StringPool、final、异常体系、泛型擦除 |
| 集合 | ArrayList 扩容、HashMap put/扩容/树化/并发问题、ConcurrentHashMap 实现、HashSet 原理、fail-fast |
| JVM | 内存区域与 OOM 场景、类加载双亲委派与破坏、GC Roots 与三色标记、CMS/G1/ZGC、调优参数 |
| 并发 | synchronized 锁升级与偏向锁取消、volatile 与 JMM  happen-before、CAS/ABA、AQS、ReentrantLock 公平性、ThreadLocal 泄漏、线程池参数与执行流程、死锁定位 |
| IO/网络 | BIO/NIO/AIO 区别、Selector 原理、TCP 三次握手四次挥手、TIME_WAIT、粘包拆包、HTTP/HTTPS、状态码 |
| 数据库 | 索引结构、最左前缀、回表与覆盖索引、EXPLAIN、事务隔离与 MVCC、间隙锁与幻读、redo/undo/binlog、两阶段提交、主从延迟、慢 SQL 优化 |
| 框架 | Spring IOC 循环依赖三级缓存、Bean 生命周期、AOP 代理方式与切点、@Transactional 失效场景、SpringBoot 自动配置原理、MyBatis #{} 与 ${}、一级二级缓存 |
| 分布式/工程 | 分布式 ID、幂等、限流、缓存一致性、消息队列可靠投递、日志链路追踪、接口规范 |

## 高频追问链路示例

- HashMap → 为什么链表转红黑树阈值是 8 → 为什么树化还要求数组长度 >=64 → 扩容为什么是 2 倍 → ConcurrentHashMap 如何保证线程安全 → 为什么 JDK8 放弃分段锁。
- @Transactional → 事务传播行为 → 哪些场景事务失效（自调用、受检异常未指定 rollbackFor、异常被 catch、非 public 方法、引擎不支持事务）→ 与 MyBatis SqlSession 如何绑定同一连接。
- 索引 → B+Tree 为什么比 B 树适合数据库 → 聚簇与二级索引区别 → 回表与覆盖索引 → 索引失效场景 → 如何定位并优化一条慢 SQL。

## 面试表达要点

- 先给结论，再展开机制，最后给适用场景与边界条件。
- 结合项目中的真实参数、报错与实测数据说明，不背定义。
- 对不确定的技术点给出可验证的排查路径（如 EXPLAIN、jstack、SHOW ENGINE INNODB STATUS），不猜测结论。
