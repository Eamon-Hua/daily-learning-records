# Java JVM 内存区域

记于 2026.12.01

JVM 运行时数据区按用途分为六块：程序计数器、虚拟机栈、本地方法栈、堆、方法区（元空间）、运行时常量池。线程私有：程序计数器、虚拟机栈、本地方法栈；线程共享：堆、方法区。

## 程序计数器（PC Register）

- 当前线程正在执行的字节码指令地址，分支、循环、跳转、异常恢复都靠它定位
- 线程私有，每个线程一个，生命周期与线程相同
- 执行 Java 方法时存字节码指令地址；执行 native 方法时值为 undefined
- 唯一一个不会发生 OutOfMemoryError 的区域

## 虚拟机栈（JVM Stack）

- 线程私有，每个方法调用对应一个栈帧（Frame）入栈，方法结束出栈
- 栈帧结构：局部变量表、操作数栈、动态链接、方法出口
- 局部变量表存基本类型、对象引用（reference）、returnAddress，编译期确定大小
- 两个异常：栈深度超过限制抛 StackOverflowError（如递归无终止）；栈动态扩展失败抛 OutOfMemoryError

-Xss 设置栈大小，如 -Xss1m。栈越大，可创建的线程数越少。

## 本地方法栈（Native Method Stack）

为 native 方法服务，HotSpot 中与虚拟机栈合并实现，同样抛 StackOverflowError 和 OutOfMemoryError。

## 堆（Heap）

- 线程共享，存放对象实例和数组，是 GC 管理的主要区域（`GC 堆`）
- JDK7 起字符串常量池从方法区移到堆中
- 逻辑分代：新生代（Eden + Survivor From/To）和老年代，比例默认 1:2
- 物理上可以不连续，逻辑连续即可
- 参数：`-Xms` 初始堆、`-Xmx` 最大堆，生产环境通常设成一样避免扩容抖动
- 堆满且 GC 无法回收足够空间抛 `java.lang.OutOfMemoryError: Java heap space`

对象分配流程：新对象优先在 Eden 分配 → Eden 满触发 Minor GC → 存活对象移到 Survivor → 多次存活（默认 15 次）晋升老年代 → 老年代满触发 Full GC。

## 方法区（Method Area）

- 线程共享，存已被虚拟机加载的类信息、常量、静态变量、即时编译器编译后的代码
- HotSpot 实现变迁：JDK7 用永久代（PermGen），字符串常量池移出到堆；JDK8 改为元空间（Metaspace），使用**本地内存**而非堆内存
- 元空间默认无上限，受本机物理内存限制，-XX:MetaspaceSize 和 -XX:MaxMetaspaceSize 设置
- 满时抛 `OutOfMemoryError: Metaspace`，常见原因是动态生成类太多（反射、代理、CGLIB）且 ClassLoader 未释放
- JDK6 字符串常量池在永久代，JDK7 移到堆，JDK8 起永久代被元空间取代

## 运行时常量池

方法区的一部分，存编译期生成的字面量和符号引用，运行期也可通过 String.intern() 加入常量。JDK7 起字符串常量池单独放在堆里。

## 直接内存（Direct Memory）

不属于运行时数据区，但使用频繁：NIO 的 DirectByteBuffer 在堆外分配内存，通过 -XX:MaxDirectMemorySize 限制，默认与 -Xmx 相同。堆外内存不足同样抛 OutOfMemoryError。

## 栈与堆的分工

- 栈存局部变量和方法调用现场，生命周期随方法，速度快、空间小
- 堆存对象实体，由 GC 回收，空间大
- 局部变量表里的 `Object obj = new Object()`：obj 引用在栈上，new 出来的对象在堆上
