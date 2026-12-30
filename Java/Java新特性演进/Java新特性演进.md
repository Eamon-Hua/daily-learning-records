# Java 新特性演进：8 到 21 的关键变化

记于 2026.12.30

## 版本脉络

| 版本 | 关键特性 |
|---|---|
| Java 8 | Lambda、函数式接口、Stream API、Optional、接口 default/static 方法、java.time、CompletableFuture |
| Java 9 | 模块系统 Jigsaw、List.of/Set.of/Map.of 不可变集合、接口私有方法、JShell、响应式流 Flow |
| Java 10 | var 局部变量类型推断（仅限局部变量，不改变静态类型） |
| Java 11（LTS） | HttpClient、String.isBlank/repeat/strip、Files.readString/writeString、单文件源码直接运行 |
| Java 14 | switch 表达式正式版、record 预览、更有用的 NullPointerException 提示 |
| Java 15 | 文本块正式版、隐藏类、ZGC 生产可用 |
| Java 16 | record 正式版、Stream.toList()、instanceof 模式匹配正式版 |
| Java 17（LTS） | sealed 密封类/接口、强化随机数生成器、移除 CMS 与 RMI 激活 |
| Java 21（LTS） | 虚拟线程、SequencedCollection、分代 ZGC、switch 模式匹配、字符串模板预览 |

## 语言层特性

- `var`：编译期推断局部变量类型，不能用于字段、方法参数、返回类型或 null 初始化。
- `record`：不可变数据载体，自动生成 final 类、私有 final 字段、全参构造器、访问器、equals/hashCode/toString；适合 DTO 与值对象，可追加紧凑构造器做校验。
- `sealed`：用 `permits` 限定允许的子类，子类必须是 final/sealed/non-sealed 之一，与 switch 模式匹配配合可做穷尽检查。
- switch 表达式：`case A, B -> value` 箭头语法不贯穿，可作为表达式返回值；yield 用于多语句分支返回值。
- 文本块：三引号多行字符串，自动去除公共缩进，适合 JSON、SQL 模板。

## 虚拟线程

- 虚拟线程由 JVM 调度，挂载在少量平台线程（carrier thread）上运行；遇到阻塞 IO 时卸载，释放载体线程。
- `Thread.ofVirtual().start(...)`、`Executors.newVirtualThreadPerTaskExecutor()` 创建；适合高并发 IO 密集型任务（HTTP 调用、数据库访问），不提升 CPU 密集型任务吞吐。
- 注意事项：synchronized 代码块内阻塞会钉住载体线程（pinning），长时同步块应改用 ReentrantLock；虚拟线程栈内存按需增长，不要池化虚拟线程。

## 集合与 API

- `List.of` / `Map.of` 返回不可变集合，禁止 null 元素；`Stream.toList()` 返回不可变 List，与 `Collectors.toList()` 的可变 List 不同。
- `SequencedCollection` 提供 `getFirst()` / `getLast()` / `reversed()`，统一 List/Deque/LinkedHashSet 的首尾访问。
- LTS 选型：生产常用 8、17、21；从 8 升级到 17/21 需评估反射封禁（--add-opens）、内部 API 移除与 GC 参数变化。
