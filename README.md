# 每日学习记录

> 自学 Java 与 MySQL 的日常记录，采用**费曼学习法**：先自己讲明白，再整理输出。

---

## 文档简介

💡 每天学到的知识点写成一份笔记加一份能直接跑的代码。

🔔 从 2026 年 11 月开始记录，跟随尚硅谷宋红康的 Java 与 MySQL 课程推进。

✅ 供自己复盘，也供同样在自学的同学参考。

---

## 目录结构

```
daily-learning-records/
├── Java/
│   ├── 算术运算符/
│   ├── 封装/
│   ├── 静态/
│   ├── 继承/
│   ├── 抽象类与接口/
│   ├── 多态/
│   ├── Object类/
│   ├── 异常/
│   ├── 常用类/
│   ├── 集合/
│   ├── 泛型与迭代/
│   ├── 集合进阶/
│   ├── IO流基础/
│   ├── IO流进阶/
│   ├── 多线程基础/
│   ├── 线程安全/
│   ├── 网络编程/
│   ├── Lambda表达式/
│   ├── Stream流/
│   ├── HashMap源码/
│   ├── Optional类/
│   ├── 线程池/
│   ├── JVM内存区域/
│   ├── 垃圾回收/
│   ├── 类加载机制/
│   ├── CAS与原子类/
│   ├── ThreadLocal/
│   ├── AQS概述/
│   ├── 单例模式/
│   ├── 工厂方法与代理模式/
│   ├── JUnit单元测试/
│   ├── JDBC编程/
│   ├── 日志框架/
│   ├── Java知识体系梳理/
│   ├── 并发工具/
│   ├── 阻塞队列/
│   ├── 线程池深入/
│   ├── ThreadLocal源码/
│   ├── IO模型/
│   ├── NIO三大组件/
│   ├── 网络编程进阶/
│   ├── 反射与动态代理/
│   ├── Spring入门/
│   ├── Spring AOP/
│   ├── Spring MVC请求流程/
│   ├── Spring MVC接口设计/
│   ├── MyBatis映射与动态SQL/
│   ├── MyBatis结果映射与缓存/
│   ├── SpringBoot自动配置/
│   ├── SpringBoot整合MyBatis/
│   ├── SSM整合实战/
│   ├── 项目规范与异常处理/
│   ├── Java框架体系梳理/
│   ├── Java求职准备/
│   ├── Spring事务传播与隔离/
│   ├── SpringBean生命周期与循环依赖/
│   ├── MyBatis插件与SQL执行流程/
│   ├── SpringBoot监控与Actuator/
│   ├── 分布式ID生成/
│   ├── 接口幂等与限流/
│   ├── 高并发设计模式/
│   ├── 分布式锁实现/
│   ├── JVM调优与故障排查/
│   ├── 类加载与字节码增强/
│   ├── Spring Cloud微服务基础/
│   ├── 接口安全与鉴权/
│   ├── Java内存模型与volatile/
│   ├── 序列化与RPC基础/
│   ├── 并发集合源码/
│   ├── Java新特性演进/
│   ├── 异步编排与CompletableFuture/
│   └── Java系统设计冲刺/
└── MySQL/
    ├── 约束/
    ├── 视图/
    ├── 变量/
    ├── 存储过程/
    ├── 存储函数/
    ├── 流程控制/
    ├── 游标/
    ├── 触发器/
    ├── 事务/
    ├── MySQL8新特性/
    ├── 索引概述/
    ├── 索引操作/
    ├── 执行计划/
    ├── SQL优化/
    ├── 锁机制/
    ├── MVCC/
    ├── 日志体系/
    ├── 主从复制/
    ├── 存储引擎/
    ├── 慢查询日志/
    ├── 权限管理/
    ├── 间隙锁与临键锁/
    ├── 递归CTE/
    ├── JSON类型/
    ├── EXPLAIN进阶/
    ├── 覆盖索引与回表/
    ├── 分库分表概念/
    ├── 事件调度器/
    ├── 临时表/
    ├── 数据导入导出/
    ├── 综合实战/
    ├── 备份恢复实战/
    ├── 面试高频梳理/
    ├── 执行计划实战/
    ├── 事务日志/
    ├── 锁等待与死锁/
    ├── 调优参数/
    ├── 分页优化/
    ├── 表设计/
    ├── 高可用/
    ├── 分库分表实战/
    ├── 慢SQL案例/
    ├── 面试真题/
    ├── 库表设计规范/
    ├── 数据迁移/
    ├── 性能监控/
    ├── 常见故障排查/
    ├── 事务隔离实现/
    ├── InnoDB体系结构/
    ├── 备份恢复策略/
    ├── 数据库安全/
    ├── 面试冲刺/
    ├── MySQL知识体系梳理/
    ├── 窗口函数实战/
    ├── CTE与递归查询实战/
    ├── InnoDB行格式与页结构/
    ├── Change Buffer与Doublewrite/
    ├── Buffer Pool调优与命中率/
    ├── redo与undo日志深度解析/
    ├── GTID主从复制与延迟治理/
    ├── MGR与InnoDB Cluster/
    ├── 临时表与内存表调优/
    ├── 连接与线程池管理/
    ├── 字符集与排序规则/
    ├── 全文索引与空间索引/
    ├── 读写分离与分库分表治理/
    ├── SQL审核与上线规范/
    ├── 锁监控与死锁日志分析/
    ├── 压测与基准测试/
    ├── MySQL8新特性进阶/
    └── 数据库架构面试综合/
```

---

## 笔记清单

| 语言 | 知识点 | 笔记 | 代码 |
| :---: | :--- | :--- | :--- |
| Java | 算术运算符 | [算术运算符.md](Java/算术运算符/算术运算符.md) | [算术运算符总结.java](Java/算术运算符/算术运算符总结.java) |
| Java | 封装 | [封装.md](Java/封装/封装.md) | [封装总结.java](Java/封装/封装总结.java) |
| Java | 静态 | [静态.md](Java/静态/静态.md) | [静态总结.java](Java/静态/静态总结.java) |
| Java | 继承 | [继承.md](Java/继承/继承.md) | [继承总结.java](Java/继承/继承总结.java) |
| Java | 抽象类与接口 | [抽象类与接口.md](Java/抽象类与接口/抽象类与接口.md) | [抽象类与接口总结.java](Java/抽象类与接口/抽象类与接口总结.java) |
| Java | 多态 | [多态.md](Java/多态/多态.md) | [多态总结.java](Java/多态/多态总结.java) |
| Java | Object类 | [Object类.md](Java/Object类/Object类.md) | [Object类总结.java](Java/Object类/Object类总结.java) |
| Java | 异常 | [异常.md](Java/异常/异常.md) | [异常总结.java](Java/异常/异常总结.java) |
| Java | 常用类 | [常用类.md](Java/常用类/常用类.md) | [常用类总结.java](Java/常用类/常用类总结.java) |
| Java | 集合 | [集合.md](Java/集合/集合.md) | [集合总结.java](Java/集合/集合总结.java) |
| Java | 泛型与迭代 | [泛型与迭代.md](Java/泛型与迭代/泛型与迭代.md) | [泛型与迭代总结.java](Java/泛型与迭代/泛型与迭代总结.java) |
| Java | 集合进阶 | [集合进阶.md](Java/集合进阶/集合进阶.md) | [集合进阶总结.java](Java/集合进阶/集合进阶总结.java) |
| Java | IO流基础 | [IO流基础.md](Java/IO流基础/IO流基础.md) | [IO流基础总结.java](Java/IO流基础/IO流基础总结.java) |
| Java | IO流进阶 | [IO流进阶.md](Java/IO流进阶/IO流进阶.md) | [IO流进阶总结.java](Java/IO流进阶/IO流进阶总结.java) |
| Java | 多线程基础 | [多线程基础.md](Java/多线程基础/多线程基础.md) | [多线程基础总结.java](Java/多线程基础/多线程基础总结.java) |
| Java | 线程安全 | [线程安全.md](Java/线程安全/线程安全.md) | [线程安全总结.java](Java/线程安全/线程安全总结.java) |
| Java | 网络编程 | [网络编程.md](Java/网络编程/网络编程.md) | [网络编程总结.java](Java/网络编程/网络编程总结.java) |
| Java | Lambda表达式 | [Lambda表达式.md](Java/Lambda表达式/Lambda表达式.md) | [Lambda表达式总结.java](Java/Lambda表达式/Lambda表达式总结.java) |
| Java | Stream流 | [Stream流.md](Java/Stream流/Stream流.md) | [Stream流总结.java](Java/Stream流/Stream流总结.java) |
| Java | HashMap源码 | [HashMap源码.md](Java/HashMap源码/HashMap源码.md) | [HashMap源码总结.java](Java/HashMap源码/HashMap源码总结.java) |
| Java | Optional类 | [Optional类.md](Java/Optional类/Optional类.md) | [Optional类总结.java](Java/Optional类/Optional类总结.java) |
| Java | 线程池 | [线程池.md](Java/线程池/线程池.md) | [线程池总结.java](Java/线程池/线程池总结.java) |
| Java | JVM内存区域 | [JVM内存区域.md](Java/JVM内存区域/JVM内存区域.md) | [JVM内存区域总结.java](Java/JVM内存区域/JVM内存区域总结.java) |
| Java | 垃圾回收 | [垃圾回收.md](Java/垃圾回收/垃圾回收.md) | [垃圾回收总结.java](Java/垃圾回收/垃圾回收总结.java) |
| Java | 类加载机制 | [类加载机制.md](Java/类加载机制/类加载机制.md) | [类加载机制总结.java](Java/类加载机制/类加载机制总结.java) |
| Java | CAS与原子类 | [CAS与原子类.md](Java/CAS与原子类/CAS与原子类.md) | [CAS与原子类总结.java](Java/CAS与原子类/CAS与原子类总结.java) |
| Java | ThreadLocal | [ThreadLocal.md](Java/ThreadLocal/ThreadLocal.md) | [ThreadLocal总结.java](Java/ThreadLocal/ThreadLocal总结.java) |
| Java | AQS概述 | [AQS概述.md](Java/AQS概述/AQS概述.md) | [AQS概述总结.java](Java/AQS概述/AQS概述总结.java) |
| Java | 单例模式 | [单例模式.md](Java/单例模式/单例模式.md) | [单例模式总结.java](Java/单例模式/单例模式总结.java) |
| Java | 工厂方法与代理模式 | [工厂方法与代理模式.md](Java/工厂方法与代理模式/工厂方法与代理模式.md) | [工厂方法与代理模式总结.java](Java/工厂方法与代理模式/工厂方法与代理模式总结.java) |
| Java | JUnit单元测试 | [JUnit单元测试.md](Java/JUnit单元测试/JUnit单元测试.md) | [JUnit单元测试总结.java](Java/JUnit单元测试/JUnit单元测试总结.java) |
| Java | JDBC编程 | [JDBC编程.md](Java/JDBC编程/JDBC编程.md) | [JDBC编程总结.java](Java/JDBC编程/JDBC编程总结.java) |
| Java | 日志框架 | [日志框架.md](Java/日志框架/日志框架.md) | [日志框架总结.java](Java/日志框架/日志框架总结.java) |
| Java | Java知识体系梳理 | [Java知识体系梳理.md](Java/Java知识体系梳理/Java知识体系梳理.md) | [Java知识体系梳理总结.java](Java/Java知识体系梳理/Java知识体系梳理总结.java) |
| Java | 并发工具 | [并发工具.md](Java/并发工具/并发工具.md) | [并发工具总结.java](Java/并发工具/并发工具总结.java) |
| Java | 阻塞队列 | [阻塞队列.md](Java/阻塞队列/阻塞队列.md) | [阻塞队列总结.java](Java/阻塞队列/阻塞队列总结.java) |
| Java | 线程池深入 | [线程池深入.md](Java/线程池深入/线程池深入.md) | [线程池深入总结.java](Java/线程池深入/线程池深入总结.java) |
| Java | ThreadLocal源码 | [ThreadLocal源码.md](Java/ThreadLocal源码/ThreadLocal源码.md) | [ThreadLocal源码总结.java](Java/ThreadLocal源码/ThreadLocal源码总结.java) |
| Java | IO模型 | [IO模型.md](Java/IO模型/IO模型.md) | [IO模型总结.java](Java/IO模型/IO模型总结.java) |
| Java | NIO三大组件 | [NIO三大组件.md](Java/NIO三大组件/NIO三大组件.md) | [NIO三大组件总结.java](Java/NIO三大组件/NIO三大组件总结.java) |
| Java | 网络编程进阶 | [网络编程进阶.md](Java/网络编程进阶/网络编程进阶.md) | [网络编程进阶总结.java](Java/网络编程进阶/网络编程进阶总结.java) |
| Java | 反射与动态代理 | [反射与动态代理.md](Java/反射与动态代理/反射与动态代理.md) | [反射与动态代理总结.java](Java/反射与动态代理/反射与动态代理总结.java) |
| Java | Spring入门 | [Spring入门.md](Java/Spring入门/Spring入门.md) | [Spring入门总结.java](Java/Spring入门/Spring入门总结.java) |
| Java | Spring AOP | [Spring AOP.md](Java/Spring%20AOP/Spring%20AOP.md) | [Spring AOP总结.java](Java/Spring%20AOP/Spring%20AOP总结.java) |
| Java | Spring MVC请求流程 | [Spring MVC请求流程.md](Java/Spring%20MVC请求流程/Spring%20MVC请求流程.md) | [Spring MVC请求流程总结.java](Java/Spring%20MVC请求流程/Spring%20MVC请求流程总结.java) |
| Java | Spring MVC接口设计 | [Spring MVC接口设计.md](Java/Spring%20MVC接口设计/Spring%20MVC接口设计.md) | [Spring MVC接口设计总结.java](Java/Spring%20MVC接口设计/Spring%20MVC接口设计总结.java) |
| Java | MyBatis映射与动态SQL | [MyBatis映射与动态SQL.md](Java/MyBatis映射与动态SQL/MyBatis映射与动态SQL.md) | [MyBatis映射与动态SQL总结.java](Java/MyBatis映射与动态SQL/MyBatis映射与动态SQL总结.java) |
| Java | MyBatis结果映射与缓存 | [MyBatis结果映射与缓存.md](Java/MyBatis结果映射与缓存/MyBatis结果映射与缓存.md) | [MyBatis结果映射与缓存总结.java](Java/MyBatis结果映射与缓存/MyBatis结果映射与缓存总结.java) |
| Java | SpringBoot自动配置 | [SpringBoot自动配置.md](Java/SpringBoot自动配置/SpringBoot自动配置.md) | [SpringBoot自动配置总结.java](Java/SpringBoot自动配置/SpringBoot自动配置总结.java) |
| Java | SpringBoot整合MyBatis | [SpringBoot整合MyBatis.md](Java/SpringBoot整合MyBatis/SpringBoot整合MyBatis.md) | [SpringBoot整合MyBatis总结.java](Java/SpringBoot整合MyBatis/SpringBoot整合MyBatis总结.java) |
| Java | SSM整合实战 | [SSM整合实战.md](Java/SSM整合实战/SSM整合实战.md) | [SSM整合实战总结.java](Java/SSM整合实战/SSM整合实战总结.java) |
| Java | 项目规范与异常处理 | [项目规范与异常处理.md](Java/项目规范与异常处理/项目规范与异常处理.md) | [项目规范与异常处理总结.java](Java/项目规范与异常处理/项目规范与异常处理总结.java) |
| Java | Java框架体系梳理 | [Java框架体系梳理.md](Java/Java框架体系梳理/Java框架体系梳理.md) | [Java框架体系梳理总结.java](Java/Java框架体系梳理/Java框架体系梳理总结.java) |
| Java | Java求职准备 | [Java求职准备.md](Java/Java求职准备/Java求职准备.md) | [Java求职准备总结.java](Java/Java求职准备/Java求职准备总结.java) |
| MySQL | 约束 | [约束.md](MySQL/约束/约束.md) | [约束练习.sql](MySQL/约束/约束练习.sql) |
| MySQL | 视图 | [视图.md](MySQL/视图/视图.md) | [视图练习.sql](MySQL/视图/视图练习.sql) |
| MySQL | 变量 | [变量.md](MySQL/变量/变量.md) | [变量练习.sql](MySQL/变量/变量练习.sql) |
| MySQL | 存储过程 | [存储过程.md](MySQL/存储过程/存储过程.md) | [存储过程练习.sql](MySQL/存储过程/存储过程练习.sql) |
| MySQL | 存储函数 | [存储函数.md](MySQL/存储函数/存储函数.md) | [存储函数练习.sql](MySQL/存储函数/存储函数练习.sql) |
| MySQL | 流程控制 | [流程控制.md](MySQL/流程控制/流程控制.md) | [流程控制练习.sql](MySQL/流程控制/流程控制练习.sql) |
| MySQL | 游标 | [游标.md](MySQL/游标/游标.md) | [游标练习.sql](MySQL/游标/游标练习.sql) |
| MySQL | 触发器 | [触发器.md](MySQL/触发器/触发器.md) | [触发器练习.sql](MySQL/触发器/触发器练习.sql) |
| MySQL | 事务 | [事务.md](MySQL/事务/事务.md) | [事务练习.sql](MySQL/事务/事务练习.sql) |
| MySQL | MySQL8新特性 | [MySQL8新特性.md](MySQL/MySQL8新特性/MySQL8新特性.md) | [MySQL8新特性练习.sql](MySQL/MySQL8新特性/MySQL8新特性练习.sql) |
| MySQL | 索引概述 | [索引概述.md](MySQL/索引概述/索引概述.md) | [索引概述练习.sql](MySQL/索引概述/索引概述练习.sql) |
| MySQL | 索引操作 | [索引操作.md](MySQL/索引操作/索引操作.md) | [索引操作练习.sql](MySQL/索引操作/索引操作练习.sql) |
| MySQL | 执行计划 | [执行计划.md](MySQL/执行计划/执行计划.md) | [执行计划练习.sql](MySQL/执行计划/执行计划练习.sql) |
| MySQL | SQL优化 | [SQL优化.md](MySQL/SQL优化/SQL优化.md) | [SQL优化练习.sql](MySQL/SQL优化/SQL优化练习.sql) |
| MySQL | 锁机制 | [锁机制.md](MySQL/锁机制/锁机制.md) | [锁机制练习.sql](MySQL/锁机制/锁机制练习.sql) |
| MySQL | MVCC | [MVCC.md](MySQL/MVCC/MVCC.md) | [MVCC练习.sql](MySQL/MVCC/MVCC练习.sql) |
| MySQL | 日志体系 | [日志体系.md](MySQL/日志体系/日志体系.md) | [日志体系练习.sql](MySQL/日志体系/日志体系练习.sql) |
| MySQL | 主从复制 | [主从复制.md](MySQL/主从复制/主从复制.md) | [主从复制练习.sql](MySQL/主从复制/主从复制练习.sql) |
| MySQL | 存储引擎 | [存储引擎.md](MySQL/存储引擎/存储引擎.md) | [存储引擎练习.sql](MySQL/存储引擎/存储引擎练习.sql) |
| MySQL | 慢查询日志 | [慢查询日志.md](MySQL/慢查询日志/慢查询日志.md) | [慢查询日志练习.sql](MySQL/慢查询日志/慢查询日志练习.sql) |
| MySQL | 权限管理 | [权限管理.md](MySQL/权限管理/权限管理.md) | [权限管理练习.sql](MySQL/权限管理/权限管理练习.sql) |
| MySQL | 间隙锁与临键锁 | [间隙锁与临键锁.md](MySQL/间隙锁与临键锁/间隙锁与临键锁.md) | [间隙锁与临键锁练习.sql](MySQL/间隙锁与临键锁/间隙锁与临键锁练习.sql) |
| MySQL | 递归CTE | [递归CTE.md](MySQL/递归CTE/递归CTE.md) | [递归CTE练习.sql](MySQL/递归CTE/递归CTE练习.sql) |
| MySQL | JSON类型 | [JSON类型.md](MySQL/JSON类型/JSON类型.md) | [JSON类型练习.sql](MySQL/JSON类型/JSON类型练习.sql) |
| MySQL | EXPLAIN进阶 | [EXPLAIN进阶.md](MySQL/EXPLAIN进阶/EXPLAIN进阶.md) | [EXPLAIN进阶练习.sql](MySQL/EXPLAIN进阶/EXPLAIN进阶练习.sql) |
| MySQL | 覆盖索引与回表 | [覆盖索引与回表.md](MySQL/覆盖索引与回表/覆盖索引与回表.md) | [覆盖索引与回表练习.sql](MySQL/覆盖索引与回表/覆盖索引与回表练习.sql) |
| MySQL | 分库分表概念 | [分库分表概念.md](MySQL/分库分表概念/分库分表概念.md) | [分库分表概念练习.sql](MySQL/分库分表概念/分库分表概念练习.sql) |
| MySQL | 事件调度器 | [事件调度器.md](MySQL/事件调度器/事件调度器.md) | [事件调度器练习.sql](MySQL/事件调度器/事件调度器练习.sql) |
| MySQL | 临时表 | [临时表.md](MySQL/临时表/临时表.md) | [临时表练习.sql](MySQL/临时表/临时表练习.sql) |
| MySQL | 数据导入导出 | [数据导入导出.md](MySQL/数据导入导出/数据导入导出.md) | [数据导入导出练习.sql](MySQL/数据导入导出/数据导入导出练习.sql) |
| MySQL | 综合实战 | [综合实战.md](MySQL/综合实战/综合实战.md) | [综合实战练习.sql](MySQL/综合实战/综合实战练习.sql) |
| MySQL | 备份恢复实战 | [备份恢复实战.md](MySQL/备份恢复实战/备份恢复实战.md) | [备份恢复实战练习.sql](MySQL/备份恢复实战/备份恢复实战练习.sql) |
| MySQL | 面试高频梳理 | [面试高频梳理.md](MySQL/面试高频梳理/面试高频梳理.md) | [面试高频梳理练习.sql](MySQL/面试高频梳理/面试高频梳理练习.sql) |
| MySQL | 执行计划实战 | [执行计划实战.md](MySQL/执行计划实战/执行计划实战.md) | [执行计划实战练习.sql](MySQL/执行计划实战/执行计划实战练习.sql) |
| MySQL | 事务日志 | [事务日志.md](MySQL/事务日志/事务日志.md) | [事务日志练习.sql](MySQL/事务日志/事务日志练习.sql) |
| MySQL | 锁等待与死锁 | [锁等待与死锁.md](MySQL/锁等待与死锁/锁等待与死锁.md) | [锁等待与死锁练习.sql](MySQL/锁等待与死锁/锁等待与死锁练习.sql) |
| MySQL | 调优参数 | [调优参数.md](MySQL/调优参数/调优参数.md) | [调优参数练习.sql](MySQL/调优参数/调优参数练习.sql) |
| MySQL | 分页优化 | [分页优化.md](MySQL/分页优化/分页优化.md) | [分页优化练习.sql](MySQL/分页优化/分页优化练习.sql) |
| MySQL | 表设计 | [表设计.md](MySQL/表设计/表设计.md) | [表设计练习.sql](MySQL/表设计/表设计练习.sql) |
| MySQL | 高可用 | [高可用.md](MySQL/高可用/高可用.md) | [高可用练习.sql](MySQL/高可用/高可用练习.sql) |
| MySQL | 分库分表实战 | [分库分表实战.md](MySQL/分库分表实战/分库分表实战.md) | [分库分表实战练习.sql](MySQL/分库分表实战/分库分表实战练习.sql) |
| MySQL | 慢SQL案例 | [慢SQL案例.md](MySQL/慢SQL案例/慢SQL案例.md) | [慢SQL案例练习.sql](MySQL/慢SQL案例/慢SQL案例练习.sql) |
| MySQL | 面试真题 | [面试真题.md](MySQL/面试真题/面试真题.md) | [面试真题练习.sql](MySQL/面试真题/面试真题练习.sql) |
| MySQL | 库表设计规范 | [库表设计规范.md](MySQL/库表设计规范/库表设计规范.md) | [库表设计规范练习.sql](MySQL/库表设计规范/库表设计规范练习.sql) |
| MySQL | 数据迁移 | [数据迁移.md](MySQL/数据迁移/数据迁移.md) | [数据迁移练习.sql](MySQL/数据迁移/数据迁移练习.sql) |
| MySQL | 性能监控 | [性能监控.md](MySQL/性能监控/性能监控.md) | [性能监控练习.sql](MySQL/性能监控/性能监控练习.sql) |
| MySQL | 常见故障排查 | [常见故障排查.md](MySQL/常见故障排查/常见故障排查.md) | [常见故障排查练习.sql](MySQL/常见故障排查/常见故障排查练习.sql) |
| MySQL | 事务隔离实现 | [事务隔离实现.md](MySQL/事务隔离实现/事务隔离实现.md) | [事务隔离实现练习.sql](MySQL/事务隔离实现/事务隔离实现练习.sql) |
| MySQL | InnoDB体系结构 | [InnoDB体系结构.md](MySQL/InnoDB体系结构/InnoDB体系结构.md) | [InnoDB体系结构练习.sql](MySQL/InnoDB体系结构/InnoDB体系结构练习.sql) |
| MySQL | 备份恢复策略 | [备份恢复策略.md](MySQL/备份恢复策略/备份恢复策略.md) | [备份恢复策略练习.sql](MySQL/备份恢复策略/备份恢复策略练习.sql) |
| MySQL | 数据库安全 | [数据库安全.md](MySQL/数据库安全/数据库安全.md) | [数据库安全练习.sql](MySQL/数据库安全/数据库安全练习.sql) |
| MySQL | 面试冲刺 | [面试冲刺.md](MySQL/面试冲刺/面试冲刺.md) | [面试冲刺练习.sql](MySQL/面试冲刺/面试冲刺练习.sql) |
| MySQL | MySQL知识体系梳理 | [MySQL知识体系梳理.md](MySQL/MySQL知识体系梳理/MySQL知识体系梳理.md) | [MySQL知识体系梳理练习.sql](MySQL/MySQL知识体系梳理/MySQL知识体系梳理练习.sql) |
| Java | Spring事务传播与隔离 | [Spring事务传播与隔离.md](Java/Spring%E4%BA%8B%E5%8A%A1%E4%BC%A0%E6%92%AD%E4%B8%8E%E9%9A%94%E7%A6%BB/Spring%E4%BA%8B%E5%8A%A1%E4%BC%A0%E6%92%AD%E4%B8%8E%E9%9A%94%E7%A6%BB.md) | [Spring事务传播与隔离总结.java](Java/Spring%E4%BA%8B%E5%8A%A1%E4%BC%A0%E6%92%AD%E4%B8%8E%E9%9A%94%E7%A6%BB/Spring%E4%BA%8B%E5%8A%A1%E4%BC%A0%E6%92%AD%E4%B8%8E%E9%9A%94%E7%A6%BB%E6%80%BB%E7%BB%93.java) |
| Java | SpringBean生命周期与循环依赖 | [SpringBean生命周期与循环依赖.md](Java/SpringBean%E7%94%9F%E5%91%BD%E5%91%A8%E6%9C%9F%E4%B8%8E%E5%BE%AA%E7%8E%AF%E4%BE%9D%E8%B5%96/SpringBean%E7%94%9F%E5%91%BD%E5%91%A8%E6%9C%9F%E4%B8%8E%E5%BE%AA%E7%8E%AF%E4%BE%9D%E8%B5%96.md) | [SpringBean生命周期与循环依赖总结.java](Java/SpringBean%E7%94%9F%E5%91%BD%E5%91%A8%E6%9C%9F%E4%B8%8E%E5%BE%AA%E7%8E%AF%E4%BE%9D%E8%B5%96/SpringBean%E7%94%9F%E5%91%BD%E5%91%A8%E6%9C%9F%E4%B8%8E%E5%BE%AA%E7%8E%AF%E4%BE%9D%E8%B5%96%E6%80%BB%E7%BB%93.java) |
| MySQL | 窗口函数实战 | [窗口函数实战.md](MySQL/%E7%AA%97%E5%8F%A3%E5%87%BD%E6%95%B0%E5%AE%9E%E6%88%98/%E7%AA%97%E5%8F%A3%E5%87%BD%E6%95%B0%E5%AE%9E%E6%88%98.md) | [窗口函数实战练习.sql](MySQL/%E7%AA%97%E5%8F%A3%E5%87%BD%E6%95%B0%E5%AE%9E%E6%88%98/%E7%AA%97%E5%8F%A3%E5%87%BD%E6%95%B0%E5%AE%9E%E6%88%98%E7%BB%83%E4%B9%A0.sql) |
| MySQL | CTE与递归查询实战 | [CTE与递归查询实战.md](MySQL/CTE%E4%B8%8E%E9%80%92%E5%BD%92%E6%9F%A5%E8%AF%A2%E5%AE%9E%E6%88%98/CTE%E4%B8%8E%E9%80%92%E5%BD%92%E6%9F%A5%E8%AF%A2%E5%AE%9E%E6%88%98.md) | [CTE与递归查询实战练习.sql](MySQL/CTE%E4%B8%8E%E9%80%92%E5%BD%92%E6%9F%A5%E8%AF%A2%E5%AE%9E%E6%88%98/CTE%E4%B8%8E%E9%80%92%E5%BD%92%E6%9F%A5%E8%AF%A2%E5%AE%9E%E6%88%98%E7%BB%83%E4%B9%A0.sql) |
| Java | MyBatis插件与SQL执行流程 | [MyBatis插件与SQL执行流程.md](Java/MyBatis%E6%8F%92%E4%BB%B6%E4%B8%8ESQL%E6%89%A7%E8%A1%8C%E6%B5%81%E7%A8%8B/MyBatis%E6%8F%92%E4%BB%B6%E4%B8%8ESQL%E6%89%A7%E8%A1%8C%E6%B5%81%E7%A8%8B.md) | [MyBatis插件与SQL执行流程总结.java](Java/MyBatis%E6%8F%92%E4%BB%B6%E4%B8%8ESQL%E6%89%A7%E8%A1%8C%E6%B5%81%E7%A8%8B/MyBatis%E6%8F%92%E4%BB%B6%E4%B8%8ESQL%E6%89%A7%E8%A1%8C%E6%B5%81%E7%A8%8B%E6%80%BB%E7%BB%93.java) |
| Java | SpringBoot监控与Actuator | [SpringBoot监控与Actuator.md](Java/SpringBoot%E7%9B%91%E6%8E%A7%E4%B8%8EActuator/SpringBoot%E7%9B%91%E6%8E%A7%E4%B8%8EActuator.md) | [SpringBoot监控与Actuator总结.java](Java/SpringBoot%E7%9B%91%E6%8E%A7%E4%B8%8EActuator/SpringBoot%E7%9B%91%E6%8E%A7%E4%B8%8EActuator%E6%80%BB%E7%BB%93.java) |
| MySQL | InnoDB行格式与页结构 | [InnoDB行格式与页结构.md](MySQL/InnoDB%E8%A1%8C%E6%A0%BC%E5%BC%8F%E4%B8%8E%E9%A1%B5%E7%BB%93%E6%9E%84/InnoDB%E8%A1%8C%E6%A0%BC%E5%BC%8F%E4%B8%8E%E9%A1%B5%E7%BB%93%E6%9E%84.md) | [InnoDB行格式与页结构练习.sql](MySQL/InnoDB%E8%A1%8C%E6%A0%BC%E5%BC%8F%E4%B8%8E%E9%A1%B5%E7%BB%93%E6%9E%84/InnoDB%E8%A1%8C%E6%A0%BC%E5%BC%8F%E4%B8%8E%E9%A1%B5%E7%BB%93%E6%9E%84%E7%BB%83%E4%B9%A0.sql) |
| MySQL | Change Buffer与Doublewrite | [Change Buffer与Doublewrite.md](MySQL/Change%20Buffer%E4%B8%8EDoublewrite/Change%20Buffer%E4%B8%8EDoublewrite.md) | [Change Buffer与Doublewrite练习.sql](MySQL/Change%20Buffer%E4%B8%8EDoublewrite/Change%20Buffer%E4%B8%8EDoublewrite%E7%BB%83%E4%B9%A0.sql) |
| Java | 分布式ID生成 | [分布式ID生成.md](Java/%E5%88%86%E5%B8%83%E5%BC%8FID%E7%94%9F%E6%88%90/%E5%88%86%E5%B8%83%E5%BC%8FID%E7%94%9F%E6%88%90.md) | [分布式ID生成总结.java](Java/%E5%88%86%E5%B8%83%E5%BC%8FID%E7%94%9F%E6%88%90/%E5%88%86%E5%B8%83%E5%BC%8FID%E7%94%9F%E6%88%90%E6%80%BB%E7%BB%93.java) |
| Java | 接口幂等与限流 | [接口幂等与限流.md](Java/%E6%8E%A5%E5%8F%A3%E5%B9%82%E7%AD%89%E4%B8%8E%E9%99%90%E6%B5%81/%E6%8E%A5%E5%8F%A3%E5%B9%82%E7%AD%89%E4%B8%8E%E9%99%90%E6%B5%81.md) | [接口幂等与限流总结.java](Java/%E6%8E%A5%E5%8F%A3%E5%B9%82%E7%AD%89%E4%B8%8E%E9%99%90%E6%B5%81/%E6%8E%A5%E5%8F%A3%E5%B9%82%E7%AD%89%E4%B8%8E%E9%99%90%E6%B5%81%E6%80%BB%E7%BB%93.java) |
| MySQL | Buffer Pool调优与命中率 | [Buffer Pool调优与命中率.md](MySQL/Buffer%20Pool%E8%B0%83%E4%BC%98%E4%B8%8E%E5%91%BD%E4%B8%AD%E7%8E%87/Buffer%20Pool%E8%B0%83%E4%BC%98%E4%B8%8E%E5%91%BD%E4%B8%AD%E7%8E%87.md) | [Buffer Pool调优与命中率练习.sql](MySQL/Buffer%20Pool%E8%B0%83%E4%BC%98%E4%B8%8E%E5%91%BD%E4%B8%AD%E7%8E%87/Buffer%20Pool%E8%B0%83%E4%BC%98%E4%B8%8E%E5%91%BD%E4%B8%AD%E7%8E%87%E7%BB%83%E4%B9%A0.sql) |
| MySQL | redo与undo日志深度解析 | [redo与undo日志深度解析.md](MySQL/redo%E4%B8%8Eundo%E6%97%A5%E5%BF%97%E6%B7%B1%E5%BA%A6%E8%A7%A3%E6%9E%90/redo%E4%B8%8Eundo%E6%97%A5%E5%BF%97%E6%B7%B1%E5%BA%A6%E8%A7%A3%E6%9E%90.md) | [redo与undo日志深度解析练习.sql](MySQL/redo%E4%B8%8Eundo%E6%97%A5%E5%BF%97%E6%B7%B1%E5%BA%A6%E8%A7%A3%E6%9E%90/redo%E4%B8%8Eundo%E6%97%A5%E5%BF%97%E6%B7%B1%E5%BA%A6%E8%A7%A3%E6%9E%90%E7%BB%83%E4%B9%A0.sql) |
| Java | 高并发设计模式 | [高并发设计模式.md](Java/%E9%AB%98%E5%B9%B6%E5%8F%91%E8%AE%BE%E8%AE%A1%E6%A8%A1%E5%BC%8F/%E9%AB%98%E5%B9%B6%E5%8F%91%E8%AE%BE%E8%AE%A1%E6%A8%A1%E5%BC%8F.md) | [高并发设计模式总结.java](Java/%E9%AB%98%E5%B9%B6%E5%8F%91%E8%AE%BE%E8%AE%A1%E6%A8%A1%E5%BC%8F/%E9%AB%98%E5%B9%B6%E5%8F%91%E8%AE%BE%E8%AE%A1%E6%A8%A1%E5%BC%8F%E6%80%BB%E7%BB%93.java) |
| Java | 分布式锁实现 | [分布式锁实现.md](Java/%E5%88%86%E5%B8%83%E5%BC%8F%E9%94%81%E5%AE%9E%E7%8E%B0/%E5%88%86%E5%B8%83%E5%BC%8F%E9%94%81%E5%AE%9E%E7%8E%B0.md) | [分布式锁实现总结.java](Java/%E5%88%86%E5%B8%83%E5%BC%8F%E9%94%81%E5%AE%9E%E7%8E%B0/%E5%88%86%E5%B8%83%E5%BC%8F%E9%94%81%E5%AE%9E%E7%8E%B0%E6%80%BB%E7%BB%93.java) |
| MySQL | GTID主从复制与延迟治理 | [GTID主从复制与延迟治理.md](MySQL/GTID%E4%B8%BB%E4%BB%8E%E5%A4%8D%E5%88%B6%E4%B8%8E%E5%BB%B6%E8%BF%9F%E6%B2%BB%E7%90%86/GTID%E4%B8%BB%E4%BB%8E%E5%A4%8D%E5%88%B6%E4%B8%8E%E5%BB%B6%E8%BF%9F%E6%B2%BB%E7%90%86.md) | [GTID主从复制与延迟治理练习.sql](MySQL/GTID%E4%B8%BB%E4%BB%8E%E5%A4%8D%E5%88%B6%E4%B8%8E%E5%BB%B6%E8%BF%9F%E6%B2%BB%E7%90%86/GTID%E4%B8%BB%E4%BB%8E%E5%A4%8D%E5%88%B6%E4%B8%8E%E5%BB%B6%E8%BF%9F%E6%B2%BB%E7%90%86%E7%BB%83%E4%B9%A0.sql) |
| MySQL | MGR与InnoDB Cluster | [MGR与InnoDB Cluster.md](MySQL/MGR%E4%B8%8EInnoDB%20Cluster/MGR%E4%B8%8EInnoDB%20Cluster.md) | [MGR与InnoDB Cluster练习.sql](MySQL/MGR%E4%B8%8EInnoDB%20Cluster/MGR%E4%B8%8EInnoDB%20Cluster%E7%BB%83%E4%B9%A0.sql) |
| Java | JVM调优与故障排查 | [JVM调优与故障排查.md](Java/JVM%E8%B0%83%E4%BC%98%E4%B8%8E%E6%95%85%E9%9A%9C%E6%8E%92%E6%9F%A5/JVM%E8%B0%83%E4%BC%98%E4%B8%8E%E6%95%85%E9%9A%9C%E6%8E%92%E6%9F%A5.md) | [JVM调优与故障排查总结.java](Java/JVM%E8%B0%83%E4%BC%98%E4%B8%8E%E6%95%85%E9%9A%9C%E6%8E%92%E6%9F%A5/JVM%E8%B0%83%E4%BC%98%E4%B8%8E%E6%95%85%E9%9A%9C%E6%8E%92%E6%9F%A5%E6%80%BB%E7%BB%93.java) |
| Java | 类加载与字节码增强 | [类加载与字节码增强.md](Java/%E7%B1%BB%E5%8A%A0%E8%BD%BD%E4%B8%8E%E5%AD%97%E8%8A%82%E7%A0%81%E5%A2%9E%E5%BC%BA/%E7%B1%BB%E5%8A%A0%E8%BD%BD%E4%B8%8E%E5%AD%97%E8%8A%82%E7%A0%81%E5%A2%9E%E5%BC%BA.md) | [类加载与字节码增强总结.java](Java/%E7%B1%BB%E5%8A%A0%E8%BD%BD%E4%B8%8E%E5%AD%97%E8%8A%82%E7%A0%81%E5%A2%9E%E5%BC%BA/%E7%B1%BB%E5%8A%A0%E8%BD%BD%E4%B8%8E%E5%AD%97%E8%8A%82%E7%A0%81%E5%A2%9E%E5%BC%BA%E6%80%BB%E7%BB%93.java) |
| MySQL | 临时表与内存表调优 | [临时表与内存表调优.md](MySQL/%E4%B8%B4%E6%97%B6%E8%A1%A8%E4%B8%8E%E5%86%85%E5%AD%98%E8%A1%A8%E8%B0%83%E4%BC%98/%E4%B8%B4%E6%97%B6%E8%A1%A8%E4%B8%8E%E5%86%85%E5%AD%98%E8%A1%A8%E8%B0%83%E4%BC%98.md) | [临时表与内存表调优练习.sql](MySQL/%E4%B8%B4%E6%97%B6%E8%A1%A8%E4%B8%8E%E5%86%85%E5%AD%98%E8%A1%A8%E8%B0%83%E4%BC%98/%E4%B8%B4%E6%97%B6%E8%A1%A8%E4%B8%8E%E5%86%85%E5%AD%98%E8%A1%A8%E8%B0%83%E4%BC%98%E7%BB%83%E4%B9%A0.sql) |
| MySQL | 连接与线程池管理 | [连接与线程池管理.md](MySQL/%E8%BF%9E%E6%8E%A5%E4%B8%8E%E7%BA%BF%E7%A8%8B%E6%B1%A0%E7%AE%A1%E7%90%86/%E8%BF%9E%E6%8E%A5%E4%B8%8E%E7%BA%BF%E7%A8%8B%E6%B1%A0%E7%AE%A1%E7%90%86.md) | [连接与线程池管理练习.sql](MySQL/%E8%BF%9E%E6%8E%A5%E4%B8%8E%E7%BA%BF%E7%A8%8B%E6%B1%A0%E7%AE%A1%E7%90%86/%E8%BF%9E%E6%8E%A5%E4%B8%8E%E7%BA%BF%E7%A8%8B%E6%B1%A0%E7%AE%A1%E7%90%86%E7%BB%83%E4%B9%A0.sql) |
| Java | Spring Cloud微服务基础 | [Spring Cloud微服务基础.md](Java/Spring%20Cloud%E5%BE%AE%E6%9C%8D%E5%8A%A1%E5%9F%BA%E7%A1%80/Spring%20Cloud%E5%BE%AE%E6%9C%8D%E5%8A%A1%E5%9F%BA%E7%A1%80.md) | [Spring Cloud微服务基础总结.java](Java/Spring%20Cloud%E5%BE%AE%E6%9C%8D%E5%8A%A1%E5%9F%BA%E7%A1%80/Spring%20Cloud%E5%BE%AE%E6%9C%8D%E5%8A%A1%E5%9F%BA%E7%A1%80%E6%80%BB%E7%BB%93.java) |
| Java | 接口安全与鉴权 | [接口安全与鉴权.md](Java/%E6%8E%A5%E5%8F%A3%E5%AE%89%E5%85%A8%E4%B8%8E%E9%89%B4%E6%9D%83/%E6%8E%A5%E5%8F%A3%E5%AE%89%E5%85%A8%E4%B8%8E%E9%89%B4%E6%9D%83.md) | [接口安全与鉴权总结.java](Java/%E6%8E%A5%E5%8F%A3%E5%AE%89%E5%85%A8%E4%B8%8E%E9%89%B4%E6%9D%83/%E6%8E%A5%E5%8F%A3%E5%AE%89%E5%85%A8%E4%B8%8E%E9%89%B4%E6%9D%83%E6%80%BB%E7%BB%93.java) |
| MySQL | 字符集与排序规则 | [字符集与排序规则.md](MySQL/%E5%AD%97%E7%AC%A6%E9%9B%86%E4%B8%8E%E6%8E%92%E5%BA%8F%E8%A7%84%E5%88%99/%E5%AD%97%E7%AC%A6%E9%9B%86%E4%B8%8E%E6%8E%92%E5%BA%8F%E8%A7%84%E5%88%99.md) | [字符集与排序规则练习.sql](MySQL/%E5%AD%97%E7%AC%A6%E9%9B%86%E4%B8%8E%E6%8E%92%E5%BA%8F%E8%A7%84%E5%88%99/%E5%AD%97%E7%AC%A6%E9%9B%86%E4%B8%8E%E6%8E%92%E5%BA%8F%E8%A7%84%E5%88%99%E7%BB%83%E4%B9%A0.sql) |
| MySQL | 全文索引与空间索引 | [全文索引与空间索引.md](MySQL/%E5%85%A8%E6%96%87%E7%B4%A2%E5%BC%95%E4%B8%8E%E7%A9%BA%E9%97%B4%E7%B4%A2%E5%BC%95/%E5%85%A8%E6%96%87%E7%B4%A2%E5%BC%95%E4%B8%8E%E7%A9%BA%E9%97%B4%E7%B4%A2%E5%BC%95.md) | [全文索引与空间索引练习.sql](MySQL/%E5%85%A8%E6%96%87%E7%B4%A2%E5%BC%95%E4%B8%8E%E7%A9%BA%E9%97%B4%E7%B4%A2%E5%BC%95/%E5%85%A8%E6%96%87%E7%B4%A2%E5%BC%95%E4%B8%8E%E7%A9%BA%E9%97%B4%E7%B4%A2%E5%BC%95%E7%BB%83%E4%B9%A0.sql) |
| Java | Java内存模型与volatile | [Java内存模型与volatile.md](Java/Java%E5%86%85%E5%AD%98%E6%A8%A1%E5%9E%8B%E4%B8%8Evolatile/Java%E5%86%85%E5%AD%98%E6%A8%A1%E5%9E%8B%E4%B8%8Evolatile.md) | [Java内存模型与volatile总结.java](Java/Java%E5%86%85%E5%AD%98%E6%A8%A1%E5%9E%8B%E4%B8%8Evolatile/Java%E5%86%85%E5%AD%98%E6%A8%A1%E5%9E%8B%E4%B8%8Evolatile%E6%80%BB%E7%BB%93.java) |
| Java | 序列化与RPC基础 | [序列化与RPC基础.md](Java/%E5%BA%8F%E5%88%97%E5%8C%96%E4%B8%8ERPC%E5%9F%BA%E7%A1%80/%E5%BA%8F%E5%88%97%E5%8C%96%E4%B8%8ERPC%E5%9F%BA%E7%A1%80.md) | [序列化与RPC基础总结.java](Java/%E5%BA%8F%E5%88%97%E5%8C%96%E4%B8%8ERPC%E5%9F%BA%E7%A1%80/%E5%BA%8F%E5%88%97%E5%8C%96%E4%B8%8ERPC%E5%9F%BA%E7%A1%80%E6%80%BB%E7%BB%93.java) |
| MySQL | 读写分离与分库分表治理 | [读写分离与分库分表治理.md](MySQL/%E8%AF%BB%E5%86%99%E5%88%86%E7%A6%BB%E4%B8%8E%E5%88%86%E5%BA%93%E5%88%86%E8%A1%A8%E6%B2%BB%E7%90%86/%E8%AF%BB%E5%86%99%E5%88%86%E7%A6%BB%E4%B8%8E%E5%88%86%E5%BA%93%E5%88%86%E8%A1%A8%E6%B2%BB%E7%90%86.md) | [读写分离与分库分表治理练习.sql](MySQL/%E8%AF%BB%E5%86%99%E5%88%86%E7%A6%BB%E4%B8%8E%E5%88%86%E5%BA%93%E5%88%86%E8%A1%A8%E6%B2%BB%E7%90%86/%E8%AF%BB%E5%86%99%E5%88%86%E7%A6%BB%E4%B8%8E%E5%88%86%E5%BA%93%E5%88%86%E8%A1%A8%E6%B2%BB%E7%90%86%E7%BB%83%E4%B9%A0.sql) |
| MySQL | SQL审核与上线规范 | [SQL审核与上线规范.md](MySQL/SQL%E5%AE%A1%E6%A0%B8%E4%B8%8E%E4%B8%8A%E7%BA%BF%E8%A7%84%E8%8C%83/SQL%E5%AE%A1%E6%A0%B8%E4%B8%8E%E4%B8%8A%E7%BA%BF%E8%A7%84%E8%8C%83.md) | [SQL审核与上线规范练习.sql](MySQL/SQL%E5%AE%A1%E6%A0%B8%E4%B8%8E%E4%B8%8A%E7%BA%BF%E8%A7%84%E8%8C%83/SQL%E5%AE%A1%E6%A0%B8%E4%B8%8E%E4%B8%8A%E7%BA%BF%E8%A7%84%E8%8C%83%E7%BB%83%E4%B9%A0.sql) |
| Java | 并发集合源码 | [并发集合源码.md](Java/%E5%B9%B6%E5%8F%91%E9%9B%86%E5%90%88%E6%BA%90%E7%A0%81/%E5%B9%B6%E5%8F%91%E9%9B%86%E5%90%88%E6%BA%90%E7%A0%81.md) | [并发集合源码总结.java](Java/%E5%B9%B6%E5%8F%91%E9%9B%86%E5%90%88%E6%BA%90%E7%A0%81/%E5%B9%B6%E5%8F%91%E9%9B%86%E5%90%88%E6%BA%90%E7%A0%81%E6%80%BB%E7%BB%93.java) |
| Java | Java新特性演进 | [Java新特性演进.md](Java/Java%E6%96%B0%E7%89%B9%E6%80%A7%E6%BC%94%E8%BF%9B/Java%E6%96%B0%E7%89%B9%E6%80%A7%E6%BC%94%E8%BF%9B.md) | [Java新特性演进总结.java](Java/Java%E6%96%B0%E7%89%B9%E6%80%A7%E6%BC%94%E8%BF%9B/Java%E6%96%B0%E7%89%B9%E6%80%A7%E6%BC%94%E8%BF%9B%E6%80%BB%E7%BB%93.java) |
| MySQL | 锁监控与死锁日志分析 | [锁监控与死锁日志分析.md](MySQL/%E9%94%81%E7%9B%91%E6%8E%A7%E4%B8%8E%E6%AD%BB%E9%94%81%E6%97%A5%E5%BF%97%E5%88%86%E6%9E%90/%E9%94%81%E7%9B%91%E6%8E%A7%E4%B8%8E%E6%AD%BB%E9%94%81%E6%97%A5%E5%BF%97%E5%88%86%E6%9E%90.md) | [锁监控与死锁日志分析练习.sql](MySQL/%E9%94%81%E7%9B%91%E6%8E%A7%E4%B8%8E%E6%AD%BB%E9%94%81%E6%97%A5%E5%BF%97%E5%88%86%E6%9E%90/%E9%94%81%E7%9B%91%E6%8E%A7%E4%B8%8E%E6%AD%BB%E9%94%81%E6%97%A5%E5%BF%97%E5%88%86%E6%9E%90%E7%BB%83%E4%B9%A0.sql) |
| MySQL | 压测与基准测试 | [压测与基准测试.md](MySQL/%E5%8E%8B%E6%B5%8B%E4%B8%8E%E5%9F%BA%E5%87%86%E6%B5%8B%E8%AF%95/%E5%8E%8B%E6%B5%8B%E4%B8%8E%E5%9F%BA%E5%87%86%E6%B5%8B%E8%AF%95.md) | [压测与基准测试练习.sql](MySQL/%E5%8E%8B%E6%B5%8B%E4%B8%8E%E5%9F%BA%E5%87%86%E6%B5%8B%E8%AF%95/%E5%8E%8B%E6%B5%8B%E4%B8%8E%E5%9F%BA%E5%87%86%E6%B5%8B%E8%AF%95%E7%BB%83%E4%B9%A0.sql) |
| Java | 异步编排与CompletableFuture | [异步编排与CompletableFuture.md](Java/%E5%BC%82%E6%AD%A5%E7%BC%96%E6%8E%92%E4%B8%8ECompletableFuture/%E5%BC%82%E6%AD%A5%E7%BC%96%E6%8E%92%E4%B8%8ECompletableFuture.md) | [异步编排与CompletableFuture总结.java](Java/%E5%BC%82%E6%AD%A5%E7%BC%96%E6%8E%92%E4%B8%8ECompletableFuture/%E5%BC%82%E6%AD%A5%E7%BC%96%E6%8E%92%E4%B8%8ECompletableFuture%E6%80%BB%E7%BB%93.java) |
| Java | Java系统设计冲刺 | [Java系统设计冲刺.md](Java/Java%E7%B3%BB%E7%BB%9F%E8%AE%BE%E8%AE%A1%E5%86%B2%E5%88%BA/Java%E7%B3%BB%E7%BB%9F%E8%AE%BE%E8%AE%A1%E5%86%B2%E5%88%BA.md) | [Java系统设计冲刺总结.java](Java/Java%E7%B3%BB%E7%BB%9F%E8%AE%BE%E8%AE%A1%E5%86%B2%E5%88%BA/Java%E7%B3%BB%E7%BB%9F%E8%AE%BE%E8%AE%A1%E5%86%B2%E5%88%BA%E6%80%BB%E7%BB%93.java) |
| MySQL | MySQL8新特性进阶 | [MySQL8新特性进阶.md](MySQL/MySQL8%E6%96%B0%E7%89%B9%E6%80%A7%E8%BF%9B%E9%98%B6/MySQL8%E6%96%B0%E7%89%B9%E6%80%A7%E8%BF%9B%E9%98%B6.md) | [MySQL8新特性进阶练习.sql](MySQL/MySQL8%E6%96%B0%E7%89%B9%E6%80%A7%E8%BF%9B%E9%98%B6/MySQL8%E6%96%B0%E7%89%B9%E6%80%A7%E8%BF%9B%E9%98%B6%E7%BB%83%E4%B9%A0.sql) |
| MySQL | 数据库架构面试综合 | [数据库架构面试综合.md](MySQL/%E6%95%B0%E6%8D%AE%E5%BA%93%E6%9E%B6%E6%9E%84%E9%9D%A2%E8%AF%95%E7%BB%BC%E5%90%88/%E6%95%B0%E6%8D%AE%E5%BA%93%E6%9E%B6%E6%9E%84%E9%9D%A2%E8%AF%95%E7%BB%BC%E5%90%88.md) | [数据库架构面试综合练习.sql](MySQL/%E6%95%B0%E6%8D%AE%E5%BA%93%E6%9E%B6%E6%9E%84%E9%9D%A2%E8%AF%95%E7%BB%BC%E5%90%88/%E6%95%B0%E6%8D%AE%E5%BA%93%E6%9E%B6%E6%9E%84%E9%9D%A2%E8%AF%95%E7%BB%BC%E5%90%88%E7%BB%83%E4%B9%A0.sql) |

---

## 📌 笔记约定

- 笔记随手记，重点写自己踩过的坑
- 示例代码没依赖，`javac` 直接编译就能跑；SQL 整份直接执行
