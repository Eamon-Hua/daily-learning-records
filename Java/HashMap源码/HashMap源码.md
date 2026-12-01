# Java HashMap 源码

记于 2026.11.30

HashMap 底层是哈希表，JDK8 起为数组 + 链表 + 红黑树。数组每个位置叫桶（bucket），初始容量 16，默认负载因子 0.75。

## put 的执行流程

1. 计算 key 的 hash：`(h = key.hashCode()) ^ (h >>> 16)`，高 16 位与低 16 位异或，让高位也参与寻址
2. 桶下标：`(n - 1) & hash`，n 是数组长度（2 的幂，等价于取模但更快）
3. 桶为空直接放入；不为空则比较首节点，hash 相同且 key 相同（== 或 equals）就覆盖 value
4. 是红黑树节点走树的插入；否则挂到链表尾部（尾插，JDK7 是头插）
5. 链表长度达到 8 且数组长度 ≥ 64，链表转红黑树；数组长度不足 64 时先扩容而不是树化
6. 树上节点删到 6 个以下，红黑树退化回链表

树化阈值 8 是泊松分布算出来的：负载因子 0.75 下链表长度到 8 的概率约千万分之一，正常使用很少触发。

## 扩容机制

- 元素数量超过 `容量 × 负载因子`（16 × 0.75 = 12）时触发扩容
- 新容量 = 旧容量 << 1，即翻倍，始终保持 2 的幂
- 扩容后元素要么留在原下标，要么移到 `原下标 + 旧容量` 的位置——判断依据是 hash 在新增的那个 bit 上是 0 还是 1，不用重新计算每个元素的下标
- JDK8 拆分链表时保持相对顺序（JDK7 头插法扩容会逆序，并发下可能成环死循环，这是 JDK8 改尾插的原因之一）
- 指定初始容量时 HashMap 会向上取到最近的 2 的幂：new HashMap(17) 实际容量 32

已知要存 1000 个元素，初始容量设 `(1000 / 0.75) + 1` 即 1334，实际分配 2048，避免中途扩容。

## 负载因子

0.75 是时间与空间的折中：太小则数组稀疏浪费内存，太大则冲突增多、链表变长，查询变慢。不建议修改。

## 常见问题

- key 为 null：hash 按 0 处理，存放在 table[0]，HashMap 允许一个 null key
- 线程不安全：put 并发丢数据、扩容并发数据错乱，多线程用 ConcurrentHashMap
- key 的类必须正确实现 hashCode 和 equals，且两个方法口径一致——hashCode 相同 equals 不相同，两个"相等"的 key 会同时存在
- get 时先比 hash 再比 equals，equals 重写过而 hashCode 没重写，存进去的元素 get 不回来

## 与 Hashtable 的区别

- Hashtable 线程安全（方法全加 synchronized），HashMap 不加锁
- Hashtable 不允许 null key 和 null value，HashMap 允许一个 null key、任意 null value
- Hashtable 初始容量 11，扩容 ×2+1；HashMap 16，扩容 ×2
- 替代 Hashtable 用 ConcurrentHashMap
