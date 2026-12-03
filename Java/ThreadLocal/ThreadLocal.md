# Java ThreadLocal

记于 2026.12.02

ThreadLocal 为每个线程提供变量的独立副本，同一 ThreadLocal 对象在不同线程中读写互不干扰。用于需要在多个方法间共享数据但不希望跨线程共享的场景。

## 原理

Thread 类内部有一个 `ThreadLocalMap threadLocals` 字段：

```java
// ThreadLocalMap 是 ThreadLocal 的内部类，key 是 ThreadLocal 对象本身（弱引用），value 是线程的变量副本
Thread t = Thread.currentThread();
ThreadLocalMap map = t.threadLocals;   // 每个线程一份
map.set(this, value);                  // key = 当前 ThreadLocal 实例
```

- 变量副本存在线程自己的 ThreadLocalMap 里，不在 ThreadLocal 对象里
- 不同线程用同一个 ThreadLocal 对象，各自 map 里各自一份 value
- ThreadLocalMap 的 key 是 WeakReference<ThreadLocal>（弱引用），value 是强引用

```java
ThreadLocal<String> tl = new ThreadLocal<>();
tl.set("线程A的值");      // 存到当前线程的 map
tl.get();                 // 从当前线程的 map 取
tl.remove();              // 清理当前线程的条目
```

## 基本用法

```java
private static final ThreadLocal<SimpleDateFormat> SDF =
    ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd"));  // JDK8

String format(Date date) {
    return SDF.get().format(date);   // 每个线程有自己的 SimpleDateFormat
}
```

SimpleDateFormat 不是线程安全的，用 ThreadLocal 给每个线程一个实例，避免加锁。其他典型场景：

- 保存用户上下文（登录用户 ID、TraceId），在 Service 层任意方法获取，不用层层传参
- 数据库连接/事务上下文：Spring 的 TransactionSynchronizationManager 用 ThreadLocal 绑定连接
- 线程内共享计数器、临时数据

## withInitial 与 initialValue

```java
ThreadLocal<Integer> tl = ThreadLocal.withInitial(() -> 0);  // 首次 get 时赋初值
tl.get();       // 0（调用 initialValue）
tl.set(5);
tl.get();       // 5
tl.remove();
tl.get();       // 0（回到初始默认值）
```

不重写 initialValue 时默认返回 null。

## 内存泄漏

ThreadLocalMap 的 key 是弱引用，value 是强引用。如果 ThreadLocal 对象失去强引用：

```
Thread → threadLocals → Entry(key=弱引用→null, value=强引用→对象)
```

key 被 GC 回收后变成 null，value 仍被 Entry 强引用，只要线程不结束就一直占着内存——这就是内存泄漏。线程池的线程会复用长期存活，问题尤其明显。

解决：用完 ThreadLocal **必须调用 remove()**：

```java
try {
    tl.set(数据);
    // 业务处理
} finally {
    tl.remove();    // 必须清理，尤其是在线程池环境
}
```

`ThreadLocal.remove()` 会删除当前线程 map 里对应 Entry（key + value）。

## 与 InheritableThreadLocal

子线程创建时会继承父线程的 InheritableThreadLocal 值（复制一份引用到子线程 map）。用在需要父子线程传递上下文的场景。线程池里线程复用时继承行为不符合预期，改用阿里 TransmittableThreadLocal。

## 使用边界

- ThreadLocal 不是为了解决共享变量线程安全问题——它让每个线程有自己的副本，从根上避免共享
- 不要在异步/线程池场景依赖它传递上下文，任务执行线程和提交线程不是同一个；用 TTL 或显式传参
- 作为方法间隐式传参要克制，滥用会让方法依赖不可见状态
