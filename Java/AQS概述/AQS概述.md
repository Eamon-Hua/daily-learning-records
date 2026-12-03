# Java AQS 概述

记于 2026.12.02

AQS（AbstractQueuedSynchronizer）是 JUC 包里构建锁和同步器的基础框架。ReentrantLock、CountDownLatch、Semaphore、ReentrantReadWriteLock 都基于它实现。

## 核心结构

AQS 内部维护两个关键字段：

```java
private volatile int state;                    // 同步状态
private transient volatile Node head, tail;    // CLH 队列的头尾（双向链表）
```

- state 的语义由子类定义：ReentrantLock 表示锁的重入次数；CountDownLatch 表示计数；Semaphore 表示许可数
- 队列是 FIFO 双向链表，获取资源失败的线程被包装成 Node 入队挂起，前驱节点释放时唤醒它

## 子类要实现的方法

AQS 用模板方法模式，子类按需要重写：

| 方法 | 含义 |
| :--- | :--- |
| `tryAcquire(int)` | 独占模式尝试获取资源，成功返回 true |
| `tryRelease(int)` | 独占模式尝试释放资源 |
| `tryAcquireShared(int)` | 共享模式尝试获取 |
| `tryReleaseShared(int)` | 共享模式尝试释放 |
| `isHeldExclusively()` | 是否被当前线程独占 |

模板方法（final，子类不改）：acquire / acquireShared / release / releaseShared 等，负责入队、阻塞、唤醒的通用逻辑。

## state 操作

```java
protected final int getState();             // 读状态
protected final void setState(int newState);
protected final boolean compareAndSetState(int expect, int update);  // CAS 改状态
```

## ReentrantLock 的实现

```java
// 非公平锁的 tryAcquire（简化）
protected boolean tryAcquire(int arg) {
    if (compareAndSetState(0, 1)) {           // CAS 抢锁，state 0→1
        setExclusiveOwnerThread(Thread.currentThread());
        return true;
    }
    if (getExclusiveOwnerThread() == Thread.currentThread()) {
        setState(getState() + arg);          // 可重入：同一线程重复加锁，state 累加
        return true;
    }
    return false;
}

protected boolean tryRelease(int arg) {
    int c = getState() - arg;
    if (c == 0) setExclusiveOwnerThread(null);  // state 归零才真正释放
    setState(c);
    return c == 0;
}
```

抢锁失败 → 线程入队 → LockSupport.park() 挂起；释放锁时 →  unpark 唤醒队首线程。

## CountDownLatch 的实现

```java
// CountDownLatch.Sync
tryAcquireShared(int acquires) { return getState() == 0 ? 1 : -1; }
tryReleaseShared(int releases) {
    int c = getState() - releases;
    boolean released = c == 0;
    if (released) setState(c);   // 计数归零
    return released;             // 归零时唤醒所有等待线程（共享模式）
}
```

构造时 `Sync(count)` 设置 state = count。每次 countDown() 调 releaseShared(1)，await() 调 acquireSharedInterruptibly(1)，计数未归零的线程在队列里等待。

## 独占与共享模式

- **独占（EXCLUSIVE）**：同一时刻只有一个线程能获取资源，如 ReentrantLock
- **共享（SHARED）**：多个线程可同时获取，如 CountDownLatch、Semaphore

唤醒差异：独占模式只唤醒一个后继节点；共享模式唤醒后会继续传播唤醒后面的共享节点。

## 同步队列工作流程

1. 线程调用 acquire → tryAcquire 失败 → 包装成 Node 加入队尾
2. 前驱节点是 SIGNAL 状态时，当前线程 LockSupport.park() 挂起
3. 持有线程 release → tryRelease 成功 → unpark 队首线程
4. 被唤醒线程重新尝试 tryAcquire，成功后把自己设为 head，旧 head 出队

## 条件队列（ConditionObject）

AQS 还提供 Condition 实现：await() 把线程放入条件队列并释放锁，signal() 把线程从条件队列移回同步队列重新竞争锁。Condition 配合 ReentrantLock 替代 wait/notify。

## 与 synchronized 的对比

- synchronized 是 JVM 关键字，锁升级由 JVM 管理；AQS 是 Java 层框架，可自定义同步语义
- AQS 支持公平/非公平、共享/独占、可中断、超时获取，扩展性更强
- synchronized 自动释放锁；AQS 需要手动 release，通常配合 try-finally
