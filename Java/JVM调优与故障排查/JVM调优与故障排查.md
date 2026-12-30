# Java JVM 调优与线上故障排查

记于 2026.12.25

## 运行时内存结构

- 堆：`-Xms` / `-Xmx` 设定初始与最大堆；分年轻代（Eden + Survivor0 + Survivor1）与老年代，`-XX:NewRatio` 调整老年代/年轻代比例，`-XX:SurvivorRatio` 调整 Eden/Survivor。
- 方法区（元空间）：本地内存，由 `-XX:MetaspaceSize` / `-XX:MaxMetaspaceSize` 控制，类加载过多会触发 Full GC 或 OOM: Metaspace。
- 直接内存：`-XX:MaxDirectMemorySize` 控制，NIO DirectBuffer 与网络框架使用。
- 线程栈：`-Xss` 控制单线程栈大小，递归过深抛 StackOverflowError，线程数过多消耗大量栈内存。

## 收集器与参数

| 收集器 | 特点 | 常用参数 |
|---|---|---|
| G1（JDK9+ 默认） | 面向服务端大堆，按回收收益选择 Region，兼顾吞吐与停顿 | -XX:MaxGCPauseMillis、-XX:InitiatingHeapOccupancyPercent |
| ZGC（JDK15+ 生产可用） | 并发标记与并发整理，停顿通常在毫秒级，适合超大堆 | -XX:+UseZGC、-XX:ZCollectionInterval |
| Parallel GC | 吞吐优先，年轻代与老年代均并行 STW | -XX:+UseParallelGC、-XX:MaxGCPauseMillis |

- 调优目标优先明确吞吐、延迟与内存占用中的侧重点，不以「消除 Full GC」为唯一目标。
- GC 日志：`-Xlog:gc*,gc+heap=debug:file=gc.log:time,uptime,level,tags:filecount=5,filesize=50m`。

## 常见故障与定位命令

| 现象 | 排查手段 |
|---|---|
| OOM: Java heap space | jmap -dump 或 `-XX:+HeapDumpOnOutOfMemoryError` 导出堆快照，用 MAT 看支配树与 GC Roots |
| CPU 飙高 | `top -H -p <pid>` 找高 CPU 线程 TID -> 转 16 进制 -> `jstack <pid>` 定位栈帧 |
| 线程死锁 / 阻塞 | `jstack -l <pid>` 查看 BLOCKED 与 Found one Java-level deadlock |
| GC 频繁 | `jstat -gcutil <pid> 1000` 观察 YGC/FGC、EU/OU 变化，结合 GC 日志 |
| 类加载异常 | `-verbose:class` 或 `jcmd <pid> VM.class_hierarchy` |
| 线程池堆积 | jstack 中统计 WAITING 在队列 take/poll 的线程，核对核心参数与任务耗时 |

- JDK 自带诊断工具：jps、jstat、jmap、jstack、jcmd、jinfo、jfr；优先使用 jcmd 统一入口。
- 在线排查前确认目标进程与权限，堆转储会造成 STW 且文件较大，需评估磁盘空间。
