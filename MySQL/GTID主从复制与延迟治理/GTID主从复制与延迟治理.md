# MySQL GTID 主从复制与延迟治理

记于 2026.12.24

## GTID 概念

- GTID（Global Transaction Identifier）格式 `source_uuid:transaction_id`，由产生事务的源库 UUID 与单调递增事务号组成，全局唯一。
- 开启条件：`gtid_mode = ON` 与 `ENFORCE_GTID_CONSISTENCY = ON`；从 5.7 升级需按 OFF -> OFF_PERMISSIVE -> ON_PERMISSIVE -> ON 顺序滚动设置。
- 事务提交时分配 GTID 并写入 `mysql.gtid_executed` 表与二进制日志的 `GTID_LOG_EVENT`；从库回放时沿用同一 GTID，不生成新 GTID。
- 基于 GTID 的复制用 `SOURCE_AUTO_POSITION = 1`（8.0.23 前为 MASTER_AUTO_POSITION），从库上报已执行的 GTID 集合，源库只发送缺失事务，不再依赖 binlog 文件名与位置。

## 复制线程与并行回放

- 源库 Binlog Dump（sender）线程按从库请求发送 binlog 事件；从库 IO（receiver）线程写入 relay log；SQL（applier）线程读取 relay log 回放。
- `replica_parallel_workers > 1` 启用并行回放；`replica_parallel_type = LOGICAL_CLOCK` 按事务在源库的提交组并行，`DATABASE` 按库并行（跨库事务受限）。
- `replica_preserve_commit_order = ON` 保证从库提交顺序与源库一致，避免读写分离时读到乱序提交。

## 主从延迟定位

`SHOW REPLICA STATUS` 关键字段：`Seconds_Behind_Source`（从库应用落后秒数）、`Retrieved_Gtid_Set`、`Executed_Gtid_Set`、`Replica_IO_Running`、`Replica_SQL_Running`、`Last_SQL_Error`。

延迟常见原因与处理：

| 原因 | 处理 |
|---|---|
| 大事务或批量 DDL | 拆分为小批次，避开业务高峰 |
| 从库回放单线程或并行度低 | 调大 replica_parallel_workers，使用 LOGICAL_CLOCK |
| 从库负载高、慢查询抢占资源 | 读写分离路由加权重，从库专用于回放与只读 |
| 网络抖动或磁盘 IO 瓶颈 | 检查网卡、磁盘吞吐与 relay log 写入延迟 |
| 表缺少主键 | 行事件回放退化为全表扫描，补主键 |

- `Seconds_Behind_Source` 为 0 不代表完全无延迟，需对比 `Retrieved_Gtid_Set` 与 `Executed_Gtid_Set` 的集合差。
- 跳过错误事务应使用 `SET GTID_NEXT='uuid:tid'; BEGIN; COMMIT; SET GTID_NEXT=AUTOMATIC;` 注入空事务，或重建从库，不建议 `sql_slave_skip_counter`（GTID 模式不支持）。
