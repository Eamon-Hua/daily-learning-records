# MySQL 存储引擎：InnoDB 内存结构与磁盘结构回顾

记于 2026.12.16

## 整体架构

InnoDB 采用"内存缓冲 + 磁盘持久化 + 日志先行（WAL）"的结构。更新操作先写 undo/redo 并修改内存页，再由后台线程按 Checkpoint 机制把脏页刷回磁盘；事务提交时只需保证 redo log 落盘（由 `innodb_flush_log_at_trx_commit` 控制）。

## 内存结构

- **Buffer Pool**：缓存数据页与索引页，默认 128MB，生产建议设为物理内存的 60%~75%。内部以链表管理页：Free List（空闲页）、LRU List（含 young/old 区，默认 old 占 37%，防全表扫描污染）、Flush List（脏页按修改顺序）。
- **Change Buffer**：缓存对非唯一二级索引页的插入/更新/删除，页面不在 Buffer Pool 时先记录变更，后续读页时合并（merge），减少随机 IO；唯一索引必须读页判重，无法使用。
- **Adaptive Hash Index（AHI）**：对高频访问的索引页自动构建哈希索引，加速等值查询（仅内存生效）。
- **Log Buffer**：redo log 内存缓冲，默认 16MB，按 `innodb_flush_log_at_trx_commit` 刷盘：
  - 0：每秒刷盘，宕机可能丢 1 秒事务；
  - 1（默认）：每次提交刷盘，最安全；
  - 2：提交写 OS page cache，每秒刷盘，MySQL 崩溃不丢、OS 宕机可能丢。
- 其他：Table Dictionary（表元数据缓存）、Lock System、 InnoDB I/O Threads / Purge Thread / Page Cleaner Thread。

## 磁盘结构

- **表空间（Tablespace）**：
  - System Tablespace（`ibdata1`）：存放 Change Buffer、Undo Tablespace（8.0 已独立）、元数据（8.0 数据字典移入 mysql 库）。
  - File-Per-Table Tablespace（`表名.ibd`）：`innodb_file_per_table=ON`（默认），每张表独立表空间，便于回收空间与单表迁移。
  - General Tablespace：多表共享一个 `.ibd` 文件，用 `CREATE TABLESPACE` 创建。
  - Undo Tablespace：存放 undo log，8.0 默认 2 个 `undo_001`/`undo_002`，可在线增删。
  - Temporary Tablespace：临时表与内部排序临时数据。
- **Redo Log**（`ib_logfile0/1` 或 `#innodb_redo/`）：物理日志，记录页的修改，保证崩溃恢复（crash-safe），循环写入，由 Checkpoint 推进可被覆盖的位置。
- **Doublewrite Buffer**：双写缓冲，防止页写入半页（partial page write）。脏页刷盘时先顺序写 doublewrite 文件，再写数据页，崩溃恢复时用副本修复损坏页。
- **Undo Log**：逻辑日志，记录反向操作，用于事务回滚与 MVCC 版本链；由 Purge 线程清理不再被任何 ReadView 引用的历史版本。

## 行格式与页结构

- 默认行格式 `DYNAMIC`：变长列溢出的指针存于行内，数据存溢出页；`COMPACT` 会把前 768 字节存在行内。
- 页默认 16KB（`innodb_page_size`），常见页类型：索引页（B+Tree 叶子/非叶子）、Undo 页、系统页、事务数据页、BLOB 页。
- 聚簇索引以主键组织整行数据，二级索引叶子节点存主键值，回表即按主键再查聚簇索引。

## 关键参数与观察

```sql
SHOW VARIABLES LIKE 'innodb_buffer_pool_size';
SHOW VARIABLES LIKE 'innodb_log_file_size';
SHOW VARIABLES LIKE 'innodb_flush_log_at_trx_commit';
SHOW VARIABLES LIKE 'innodb_file_per_table';
SHOW ENGINE INNODB STATUS\G
SELECT * FROM information_schema.INNODB_BUFFER_POOL_STATS;
SELECT NAME, SPACE_TYPE, FILE_FORMAT FROM information_schema.INNODB_TABLESPACES;
```

`SHOW ENGINE INNODB STATUS` 中的 `BUFFER POOL AND MEMORY`、`TRANSACTIONS`、`FILE I/O`、`LATEST DETECTED DEADLOCK` 是排查内存、事务与死锁的常用入口。
