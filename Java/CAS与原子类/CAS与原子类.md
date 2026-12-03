# Java CAS 与原子类

记于 2026.12.02

CAS（Compare And Swap）是无锁编程的基础：拿内存中的值 V、预期原值 A、新值 B，当且仅当 V == A 时把 V 改成 B，否则不改。整个过程是 CPU 原子指令，不会被线程切换打断。

## CAS 原理

```
CAS(V, A, B):
    if V == A: V = B; return true
    else: return false
```

Java 层通过 Unsafe 类调用本地方法实现，最终映射到 CPU 的 cmpxchg 指令（x86）。JDK9+ 可用 VarHandle 替代 Unsafe（官方推荐）。

## AtomicInteger

```java
AtomicInteger n = new AtomicInteger(0);
n.incrementAndGet();        // i++ 的原子版本，返回新值，底层 CAS 循环
n.getAndIncrement();        // 返回旧值
n.addAndGet(5);             // 原子加
n.compareAndSet(2, 10);     // CAS：当前值等于 2 就改成 10，返回是否成功
n.updateAndGet(x -> x * 2); // 原子应用函数
```

incrementAndGet 的实现就是自旋 CAS：

```java
public final int incrementAndGet() {
    return unsafe.getAndAddInt(this, valueOffset, 1) + 1;
}
// getAndAddInt 内部：
do {
    var5 = getIntVolatile(var1, var2);
} while (!compareAndSwapInt(var1, var2, var5, var5 + var4));  // 失败重试
```

value 字段用 volatile 修饰，保证线程间可见性。

## 原子类分类

| 类别 | 类 | 用途 |
| :--- | :--- | :--- |
| 基本类型 | AtomicInteger / AtomicLong / AtomicBoolean | 原子加减、CAS |
| 数组 | AtomicIntegerArray / AtomicLongArray / AtomicReferenceArray | 数组元素原子操作 |
| 引用类型 | AtomicReference / AtomicStampedReference / AtomicMarkableReference | 对象引用的原子更新 |
| 字段更新 | AtomicIntegerFieldUpdater | 只更新对象的某个 volatile 字段 |
| 累加器 | LongAdder / LongAccumulator | 高并发计数，比 AtomicLong 快 |
| 带版本号 | AtomicStampedReference | 解决 ABA 问题 |

AtomicInteger 高并发下所有线程在一个变量上自旋，冲突严重。JDK8 的 LongAdder 把值分散到多个 Cell 分段累加，最后求和，高并发吞吐量更高；缺点是不保证求和过程中读到精确值，不适合需要精确 CAS 的场景。

## ABA 问题

CAS 只看值是否等于预期值，一个值从 A 改成 B 又改回 A，CAS 会认为没变过——这就是 ABA。

典型场景：无锁栈中，栈顶 A 被弹出 → 又被重新压入，CAS 把顶部 A 换成新节点时可能破坏栈结构。

解决：加版本号戳（AtomicStampedReference），CAS 比较时同时校验值和版本号：

```java
AtomicStampedReference<Integer> ref =
    new AtomicStampedReference<>(100, 0);
int stamp = ref.getStamp();
ref.compareAndSet(100, 200, stamp, stamp + 1);  // 值和版本都匹配才改
```

AtomicMarkableReference 只标记是否被改过（boolean），版本粒度更粗。

使用注意：AtomicStampedReference 的 compareAndSet 用 `==` 比较**引用**（不是 equals）。泛型用包装类型时要留意——Integer 缓存范围是 -128~127，超出范围的 `valueOf()` 每次产生新对象，即使数值相等 CAS 也会失败。用字符串字面量或缓存范围内的值可避免。

## CAS 的三个问题

1. **ABA 问题**：用 AtomicStampedReference 加版本号解决
2. **自旋开销**：CAS 失败会一直重试，高冲突场景消耗 CPU；LongAdder 分段 reduce 冲突
3. **只能保证一个变量的原子操作**：多个变量需要原子更新用 AtomicReference 封装成对象，或者加锁

## Unsafe 与 VarHandle

Unsafe 提供 CAS、内存分配、对象操作等底层能力，但方法名和偏移量容易写错，官方不鼓励直接使用。JDK9 引入 VarHandle 提供类型安全的变量句柄：

```java
var handle = MethodHandles.lookup()
    .findVarHandle(类.class, "字段名", 字段类型.class);
handle.compareAndSet(对象, 预期值, 新值);
```

## CAS 与 synchronized 的选择

- 低冲突：CAS 无锁，无线程切换开销，性能好
- 高冲突：CAS 自旋消耗 CPU，synchronized 锁升级（偏向 → 轻量 → 重量）反而更稳
- 复杂临界区（多变量、多步骤）：用 synchronized 或 Lock
