# Java 课程复盘：基础到框架知识脉络、思维导图整理

记于 2026.12.18

## 知识脉络（思维导图结构）

```
Java
├── 语言基础
│   ├── 数据类型、运算符、流程控制、数组
│   ├── 面向对象：封装、继承、多态、抽象类与接口、Object 类
│   ├── 关键字：static、final、this/super、异常（ checked / unchecked）
│   ├── 泛型、反射、注解、Lambda、Stream、Optional
│   └── 常用类：String、StringBuilder、日期时间、Math、Random、常用类
├── 集合
│   ├── List：ArrayList（数组）、LinkedList（双向链表）、Vector
│   ├── Set：HashSet（HashMap）、LinkedHashSet、TreeSet（红黑树）
│   ├── Map：HashMap（数组+链表+红黑树、扩容、树化）、LinkedHashMap、TreeMap、ConcurrentHashMap
│   └── Queue/Deque：ArrayDeque、PriorityQueue、阻塞队列
├── JVM 与并发
│   ├── JVM 内存区域：堆、元空间、虚拟机栈、本地方法栈、程序计数器
│   ├── 类加载：加载→验证→准备→解析→初始化，双亲委派
│   ├── 垃圾回收：可达性分析、三色标记、标记清除/复制/整理、分代收集、GC Roots
│   ├── 多线程基础：线程创建、生命周期、synchronized、volatile、JMM、wait/notify
│   ├── 并发工具：Lock/AQS、CAS 与原子类、CountDownLatch、CyclicBarrier、Semaphore、ThreadLocal
│   └── 线程池：七大参数、任务队列、四种拒绝策略、扩容流程、监控
├── IO 与网络
│   ├── IO 流：字节流/字符流、缓冲流、转换流、对象序列化、File
│   ├── IO 模型：BIO、NIO、AIO
│   ├── NIO 三大组件：Channel、Buffer、Selector
│   └── 网络编程：TCP/UDP、Socket、粘包拆包、HTTP 报文
├── JDBC 与持久层
│   ├── JDBC：DriverManager、Connection、PreparedStatement、ResultSet、事务、连接池
│   ├── MyBatis：Mapper 接口、XML 映射、动态 SQL、resultMap、关联查询、一级二级缓存
│   └── 数据访问规范：DTO/VO 分离、分页、事务边界
├── Web 与框架
│   ├── Spring：IOC/DI、Bean 生命周期、AOP、事务管理、@Transactional
│   ├── Spring MVC：DispatcherServlet 请求流程、参数绑定、RESTful、拦截器、全局异常
│   ├── SpringBoot：Starter、自动配置原理、条件注解、application.yml、内嵌容器
│   └── SSM 整合：分层架构（Controller/Service/Mapper）、接口联调、日志与异常处理
├── 测试与工程化
│   ├── JUnit：@Test/@BeforeEach、断言、Mock、MockMvc
│   ├── 日志框架：SLF4J + Logback/Log4j2、级别与占位符
│   └── Maven/Gradle 依赖管理与构建
└── 设计模式与项目
    ├── 单例、工厂方法、代理（JDK 动态代理 / CGLIB）
    └── 分层架构、统一返回、全局异常、接口规范
```

## 主线关系

- 语言基础 → 集合/泛型/异常 → 面向对象抽象能力，支撑后续框架 API 的使用。
- JVM 内存与类加载 → 理解 GC、OOM、类加载冲突；JMM 与锁 → 理解并发工具与线程池。
- IO 与网络 → 理解 Web 容器与数据库连接底层。
- JDBC → MyBatis → Spring 声明式事务 → SSM/SpringBoot 分层项目。
- 反射 + 注解 + 动态代理 → Spring IOC、AOP、MyBatis Mapper 代理、SpringBoot 条件装配的共同底层机制。

## 高频核心点索引

| 主题 | 关键结论 |
|---|---|
| HashMap | 默认容量 16、负载因子 0.75，链表长度 >=8 且数组长度 >=64 树化，扩容 2 倍 |
| ConcurrentHashMap | JDK8 用 CAS + synchronized 锁桶头节点，放弃分段锁 |
| volatile | 保证可见性与禁止指令重排，不保证复合操作原子性 |
| synchronized | JVM 内置锁，锁升级：偏向锁→轻量级锁→重量级锁 |
| ThreadPoolExecutor | corePoolSize → 队列 → maximumPoolSize → 拒绝策略 |
| ThreadLocal | 每个线程独立 ThreadLocalMap，弱引用 key，不 remove 可能内存泄漏 |
| Spring IOC | BeanFactory/ApplicationContext、循环依赖三级缓存 |
| Spring AOP | JDK 动态代理（接口）/ CGLIB（子类），五种通知类型 |
| SpringBoot | @EnableAutoConfiguration 读取 AutoConfiguration.imports，按 Conditional 条件装配 |
| MyBatis | #{} 预编译防注入，${} 直接拼接；一级缓存 SqlSession，二级缓存 namespace |
