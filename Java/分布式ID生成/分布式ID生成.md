# Java 分布式 ID 生成：UUID、号段与 Snowflake

记于 2026.12.23

## 核心要求

- 全局唯一，分布式多节点并发不冲突。
- 趋势递增或单调递增，保证 InnoDB 聚簇索引写入顺序，避免页分裂。
- 高性能、低延迟，不依赖单点数据库成为瓶颈。
- 含时间维度或可解析机器信息，便于排查与排序。

## 常见方案

| 方案 | 优点 | 局限 |
|---|---|---|
| UUID | 本地生成、无中心依赖 | 128 位字符串无序，作为聚簇主键导致随机写入与页分裂，索引体积大 |
| 数据库自增 | 单调递增、实现简单 | 单点写入瓶颈；分库分表需设不同 auto_increment_increment/offset |
| 数据库号段 | 一次取一段 ID 缓存在应用内存，DB 压力降到 1/N | 号段耗尽需预取；DB 宕机期间只能消耗本地缓存 |
| 双号段（Leaf-segment） | 当前号段用尽时异步取下一号段，DB 故障时仍可继续发号 | 需维护双缓冲与负载节点 |
| Snowflake | 本地生成、趋势递增、无 DB 依赖、64 位 long | 依赖机器时钟，时钟回拨会导致重复或抛错；workerId 需分配 |
| Redis INCR | 性能好、可持久化 | 引入 Redis 依赖与网络往返，需考虑主从切换重复风险 |

## Snowflake 位分配

64 位 long：1 位符号位固定 0 + 41 位毫秒时间戳（相对自定义 epoch，约 69 年）+ 10 位工作节点（5 位 dataCenterId + 5 位 workerId，共 1024 个节点）+ 12 位序列号（每毫秒 4096 个 ID）。

- 同一毫秒内序列号递增；溢出时自旋等待下一毫秒。
- 时钟回拨：当前时间小于 lastTimestamp，回拨幅度小可等待追赶，幅度大直接抛异常拒绝发号；也可借助逻辑时钟或 ZK/etcd 持久化 lastTimestamp。
- workerId 可通过数据库、ZooKeeper 顺序节点或配置中心分配，重启后复用避免耗尽 1024 上限。

## 号段模式

- 数据库表保存 `biz_tag`、`max_id`、`step`、`version`，取号段用乐观锁更新：`UPDATE id_segment SET max_id = max_id + step, version = version + 1 WHERE biz_tag = ? AND version = ?`。
- 应用本地维护 `current` 与 `end`，发号时原子自增；达到阈值异步预取下一号段。
- 不同业务用不同 biz_tag 隔离号段；step 按峰值 QPS × 预取周期估算。
