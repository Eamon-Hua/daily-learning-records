# Java ThreadLocal 源码与内存泄漏

记于 2026.12.08

ThreadLocal 为每个线程提供独立的变量副本，线程间互不干扰。分析底层 ThreadLocalMap 结构与内存泄漏成因。

## 基本原理

Thread 类里有一个 `ThreadLocal.ThreadLocalMap threadLocals` 字段。每个 ThreadLocal 对象作为 key，把值存到当前线程自己的 Map 里。

```java
ThreadLocal<Integer> tl = new ThreadLocal<>();
tl.set(100);        // 存到当前线程的 threadLocals
Integer v = tl.get();
tl.remove();        // 用完移除
```

`set()` 的逻辑：取当前线程 `Thread.currentThread()`，拿到它的 threadLocals；不存在就创建一个 ThreadLocalMap；以当前 ThreadLocal 实例为 key 存值。所以值其实是挂在线程上的，不是挂在 ThreadLocal 上。

## ThreadLocalMap 结构

ThreadLocalMap 是定制化的哈希表，内部是 `Entry[] table`：

```java
static class Entry extends WeakReference<ThreadLocal<?>> {
    Object value;
    Entry(ThreadLocal<?> k, Object v) { super(k); value = v; }
}
```

关键点：**Entry 的 key 是 weak 引用（弱引用）指向 ThreadLocal**，value 是强引用。

- 弱引用：GC 时如果 key 只有弱引用指向它，会被回收，key 变成 null。
- 用线性探测法解决哈希冲突（不是链表）。
- 初始容量 16，扩容阈值 2/3。

## get / set 流程

- `set()`：算 `threadLocalHashCode & (len-1)` 得下标，冲突就线性探测往后找空位或相同 key。过程中会清理 key 为 null 的陈旧 Entry（expungeStaleEntry）。
- `get()`：同样算下标查找，命中返回值；并对 key 为 null 的 Entry 做清理。
- `remove()`：删除当前 ThreadLocal 对应的 Entry，并清理。

每个 ThreadLocal 有一个 `threadLocalHashCode`，由原子递增的 `nextHashCode` 生成（步长 0x61c88647，斐波那契散列，让哈希分布均匀）。

## 内存泄漏成因

Entry 的 key 是弱引用：当外部对 ThreadLocal 的强引用消失后（如方法结束），GC 回收 key → key 变 null，但 value 是强引用，且 Entry 被线程 threadLocals 引用着 → value 无法回收。

如果线程是线程池里的线程（长期存活、复用），这些 key=null 的 Entry 的 value 会一直堆积，导致内存泄漏。

解决：
- 用完 ThreadLocal 后调用 `remove()` 清理（最重要）。
- 不要在线程池场景长期持有大对象。
- JDK 的 set/get 会顺带清理陈旧 Entry，但不能完全依赖。

## 与 synchronized 对比

- synchronized：多个线程共享一个变量，靠锁保证同一时刻只有一个线程访问（时间换空间）。
- ThreadLocal：每个线程一份独立副本，互不共享（空间换时间），不需要锁。

适用场景：每个线程需要独立保存上下文（如用户登录信息、事务连接、SimpleDateFormat），用 ThreadLocal 避免参数层层传递。
