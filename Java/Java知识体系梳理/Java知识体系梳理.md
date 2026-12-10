# Java 基础知识点体系梳理

记于 2026.12.04

按模块梳理 Java 基础到进阶的知识脉络，作为复盘索引。括号内是对应的笔记文件名。

## 一、语法基础

- 算术运算符、赋值、比较、逻辑、三元、位运算（算术运算符）
- 变量与数据类型：基本类型 8 种、引用类型、自动装箱拆箱
- 流程控制：if/switch/for/while/do-while、break/continue
- 数组：声明、初始化、遍历、Arrays 工具类

## 二、面向对象

- 封装：private 属性 + getter/setter，访问权限 public/protected/default/private（封装）
- 继承：extends、方法重写、super、this、构造器调用链（继承）
- 多态：父类引用指向子类对象、向上/向下转型、动态绑定（多态）
- 抽象类与接口：abstract、interface、default/static 方法、实现类（抽象类与接口）
- Object 类：equals/hashCode、toString、clone、getClass、finalize（Object类）
- 关键字：static（静态）、final、this/super

## 三、常用类与异常

- String/StringBuilder/StringBuffer、包装类、Math、Date/LocalDateTime、BigDecimal（常用类）
- 异常体系：Throwable → Error / Exception，运行时 vs 编译时异常，try-catch-finally、throws、自定义异常（异常）

## 四、集合

- Collection：List（ArrayList/LinkedList）、Set（HashSet/TreeSet）、Queue
- Map：HashMap 底层（数组+链表+红黑树、put 流程、扩容）、LinkedHashMap、TreeMap（集合、集合进阶、HashMap源码）
- 泛型：泛型类/方法/接口、通配符 extends/super、类型擦除（泛型与迭代）
- Iterator 遍历与 fail-fast、增强 for、Lambda 与 Stream（泛型与迭代、Lambda表达式、Stream流）

## 五、IO 与网络

- File 类、字节流/字符流、缓冲流、转换流、对象序列化（IO流基础、IO流进阶）
- 网络编程：TCP/UDP、Socket、URL、HTTP 基础（网络编程）

## 六、多线程与并发

- 线程创建（继承 Thread / 实现 Runnable / Callable）、生命周期、线程安全、synchronized、volatile（多线程基础、线程安全）
- 线程池：七大参数、四种拒绝策略、submit/execute（线程池）
- CAS 与原子类、AtomicStampedReference、ABA（CAS与原子类）
- ThreadLocal、ThreadLocalMap、内存泄漏（ThreadLocal）
- AQS 原理、CountDownLatch、Semaphore（AQS概述、并发工具）
- 阻塞队列：ArrayBlockingQueue、LinkedBlockingQueue（阻塞队列）

## 七、JVM 与新特性

- JVM 内存区域、垃圾回收算法与收集器、类加载机制与双亲委派（JVM内存区域、垃圾回收、类加载机制）
- Lambda、Stream、Optional、接口默认方法（Lambda表达式、Stream流、Optional类）

## 八、数据库与工程化

- JDBC：驱动、Connection、PreparedStatement、事务、连接池（JDBC编程）
- MySQL：SQL、索引、事务、锁、视图、存储过程、调优（对应 MySQL 各篇）
- 日志框架：slf4j + logback（日志框架）
- 单元测试：JUnit 注解、断言、运行原理（JUnit单元测试）
- 设计模式：单例、工厂、代理（单例模式、工厂方法与代理模式）

## 复习主线

1. 基础语法 → 面向对象三大特性 → 常用类与异常
2. 集合（List/Set/Map）+ 泛型 → IO + 网络
3. 多线程 → JVM → 并发工具与源码
4. JDBC + MySQL → 工程化（日志、测试、设计模式）
