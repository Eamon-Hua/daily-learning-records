# Java 内存模型与 volatile

记于 2026.12.29

## Java 内存模型（JMM）

- JMM 定义线程与主内存、工作内存之间的抽象关系：线程对共享变量的操作先在工作内存副本中进行，再同步回主内存；它规定了何时可见、何时可重排序，而非真实物理内存布局。
- 三大特性：原子性（synchronized/Lock 或原子类保证）、可见性（volatile/synchronized/final 保证）、有序性（volatile/synchronized/happens-before 约束重排序）。
- as-if-serial：单线程执行结果不能因重排序改变；JMM 在不改变单线程语义前提下允许编译器与处理器重排序以提升性能。

## happens-before 规则

- 程序次序规则：同一线程内按代码顺序，前面的操作 happens-before 后续操作。
- 监视器锁规则：unlock happens-before 对同一锁的后续 lock。
- volatile 变量规则：对 volatile 字段的写 happens-before 对同一字段的后续读。
- 线程启动规则：Thread.start() happens-before 被启动线程的任意操作。
- 线程终止规则：线程中所有操作 happens-before 其他线程检测到该线程结束（如 join 返回）。
- 线程中断规则：interrupt() happens-before 被中断线程检测到中断事件。
- 对象终结规则：对象构造器结束 happens-before finalize() 开始。
- 传递性：A happens-before B 且 B happens-before C，则 A happens-before C。

## volatile 语义

- 可见性：写 volatile 变量时刷新工作内存到主内存；读 volatile 变量时使工作内存失效并从主内存重读。
- 有序性：禁止特定方向的指令重排序。写 volatile 前普通写不能重排到写之后（StoreStore 屏障），写 volatile 后读不能重排到写之前（StoreLoad）；读 volatile 后普通读写不能重排到读之前（LoadLoad/LoadStore）。
- 不保证复合操作原子性：`count++` 是读、加、写三步，多线程下即使 count 为 volatile 仍会丢失更新，需用 AtomicInteger 或synchronized。
- 典型用途：状态停止标记、配置热更新开关、DCL 单例的 instance 引用（防止构造器未执行完就被其他线程拿到半初始化对象）。

## 与 synchronized / final 的对比

- synchronized 保证原子性与可见性，锁粒度大但可保护复合操作；volatile 轻量，仅保证单次读写的可见性与有序性。
- final 字段在构造器内正确初始化且对象未逸出时，对其他线程可见，不可变对象可安全发布。
- 发布共享对象的方式：静态初始化器、final 字段、volatile 引用、synchronized 内赋值与读取、放入线程安全容器。
