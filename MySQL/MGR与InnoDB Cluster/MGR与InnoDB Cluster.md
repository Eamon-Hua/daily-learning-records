# MySQL MGR 与 InnoDB Cluster

记于 2026.12.24

## Group Replication 架构

- MGR（Group Replication）是 MySQL 内置组复制插件，节点间通过组通信层（GCS / XCom）广播事务，基于多数派协议达成一致。
- 事务提交流程：本地写 binlog 与认证信息 -> 广播到组内 -> 各节点做冲突认证（基于主键/唯一键写集合）-> 多数派通过后本地回放并提交。
- 脑裂防护：只有获得多数派（N/2 + 1）的节点组可继续写入，少数派节点自动降级为只读并拒绝写入。
- 单主模式（默认）：仅一个 Primary 可写，其余为 Secondary 只读；Primary 故障时自动选举新主，应用需重连。
- 多主模式（`group_replication_single_primary_mode=OFF`）：所有节点可写，需应用保证无跨节点写冲突，冲突事务会被回滚。

## 一致性级别

`group_replication_consistency` 控制读写一致性：

| 取值 | 语义 |
|---|---|
| EVENTUAL（默认） | 主库本地提交即返回，从库可能短暂落后 |
| BEFORE_ON_PRIMARY_FAILOVER | 新主选出来后先追赶完积压再对外服务 |
| BEFORE | 事务开始前等待应用完组内此前全部事务 |
| AFTER | 事务提交等待变更同步到所有节点 |
| AFTER_AND_DEFER | 提交不等待，下一次读等待同步完成 |

## InnoDB Cluster 组成

- MySQL Server + Group Replication：提供高可用复制组。
- MySQL Shell：提供 AdminAPI（`dba.createCluster()`、`cluster.addInstance()`、`cluster.rejoinInstance()`、`cluster.status()`）完成集群编排。
- MySQL Router：对应用提供读写分离端口（默认 6446 读写、6447 只读），自动跟随 Primary 切换，应用不需感知拓扑变化。

## 限制与运维

- 必须使用 InnoDB 且每张业务表必须有显式主键；需开启 GTID、binlog 格式为 ROW、`binlog_transaction_dependency_tracking=WRITESET`。
- 节点数推荐 3 或 5（奇数），跨机房部署需考虑多数派位置与网络延迟。
- 查看成员状态：`performance_schema.replication_group_members`（ONLINE/RECOVERING/OFFLINE/ERROR）；查看认证冲突：`performance_schema.replication_group_member_stats` 的 `COUNT_TRANSACTIONS_REMOTE_IN_APPLIER_QUEUE` 与 `COUNT_TRANSACTIONS_DETECTED_IN_CONFLICT`。
- 节点离线后重新加入可用 `cluster.rejoinInstance()`；若本地GTID与组冲突需从 Primary 克隆恢复。
