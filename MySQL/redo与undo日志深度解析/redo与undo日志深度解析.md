# MySQL redo 与 undo 日志深度解析

记于 2026.12.23

## redo log

- redo 记录物理层面数据页的修改，配合 WAL（Write-Ahead Logging）：事务提交时先顺序写 redo 并持久化，脏页可在之后异步刷回表空间。
- 组成：redo log buffer（内存）与重做日志文件组（磁盘，8.0 默认 2 个文件各有 48MB，由 `innodb_redo_log_capacity` 控制）。
- LSN（Log Sequence Number）单调递增，标识 redo 写入位置；checkpoint LSN 表示之前的数据页已刷盘，崩溃恢复只需重放 checkpoint 之后的 redo。
- `innodb_flush_log_at_trx_commit`：
  - 1（默认）：每次提交都写 redo buffer 并 fsync 到磁盘，ACID 最强。
  - 2：每次提交写到操作系统页缓存，由后台线程每秒 fsync；宕机不丢，断电可能丢 1 秒事务。
  - 0：后台线程每秒写盘并 fsync；实例崩溃可能丢 1 秒事务。
- 崩溃恢复：重放已提交事务的 redo（重做），撤销未提交事务的改动（依赖 undo）。

## undo log

- undo 记录逻辑反向操作（INSERT 对应 DELETE、UPDATE 对应反向 UPDATE），用于事务回滚与 MVCC 版本链构建。
- 每行记录隐藏列 `DB_TRX_ID` 标识最近修改事务，`DB_ROLL_PTR` 指向 undo 日志中的上一版本，形成版本链；ReadView 依据该链判断可见性。
- INSERT 产生的 undo 在事务提交后即可丢弃；UPDATE/DELETE 产生的 undo 需由 purge 线程在确认无事务需要访问旧版本后清理。
- `innodb_undo_tablespaces` 控制撤销表空间数量（8.0 默认 2，独立于系统表空间），`innodb_undo_log_truncate` 开启自动回收。
- 长事务会持续保留旧版本 undo，导致表空间膨胀与查询版本链变长。

## 两阶段提交

- 开启 binlog 后，一次事务提交流程：写 redo（prepare 状态）-> 写 binlog -> redo 标记 commit。
- 崩溃恢复时若 redo 处于 prepare 且对应 binlog 完整，则自动提交事务；若 binlog 不完整则回滚，保证主从与本地数据一致。
- `sync_binlog=1` 与 `innodb_flush_log_at_trx_commit=1` 组合为「双 1」配置，保证断电不丢事务与 binlog。

## 观测

- `SHOW ENGINE INNODB STATUS` 的 `LOG` 段输出当前 LSN、Log flushed up to、Last checkpoint at 与 pending log writes。
- `information_schema.INNODB_TRX` 查看活跃事务与持续时长，定位长事务。
- `information_schema.INNODB_TABLESPACES` 中 `NAME LIKE 'undo%'` 查看撤销表空间文件。
