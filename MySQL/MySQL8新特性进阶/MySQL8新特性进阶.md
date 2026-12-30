# MySQL 8.0 新特性进阶：Instant DDL、函数索引、直方图与资源组

记于 2026.12.31

## Instant DDL 与原子 DDL

- `ALTER TABLE ... ALGORITHM=INSTANT` 在末尾新增列、修改列默认值等操作只改元数据，不拷贝表数据，大表加列瞬间完成；8.0 限制单表 instant 列数（约 64 个），超过后需重建表。
- 元数据存储于事务化数据字典，DDL 失败不会留下半完成状态；原子 DDL 保证崩溃后表结构一致。
- 查看是否支持某 DDL 的在线执行：`EXPLAIN ALTER TABLE ...`（部分版本支持）或执行时指定 `ALGORITHM=INPLACE, LOCK=NONE`，不支持会直接报错而非静默锁表。

## 函数索引与降序索引

- 函数索引对表达式结果建索引，用于查询条件中带函数或表达式的场景：
  `CREATE INDEX idx_lower_name ON t ((LOWER(name)));`
  查询需写 `WHERE LOWER(name) = 'abc'` 才能命中。
- 降序索引 `INDEX idx_a_b (a ASC, b DESC)` 支持混合排序方向的 ORDER BY，避免额外 filesort；8.0 之前 DESC 会被忽略。
- 函数索引本质为隐藏的虚拟生成列 + 普通索引，会增加写入开销。

## 直方图

- `ANALYZE TABLE t UPDATE HISTOGRAM ON col WITH N BUCKETS;` 为列收集数据分布统计，帮助优化器估算非等值条件与数据倾斜列的选择率。
- 直方图针对单列，不随 DML 自动更新，需定期刷新；等值条件优先依赖索引统计。
- 查看直方图元数据：`information_schema.COLUMN_STATISTICS` 的 `HISTOGRAM` JSON 字段；删除用 `ANALYZE TABLE t DROP HISTOGRAM ON col`。

## SET PERSIST 与资源组

- `SET PERSIST var = value` 将配置保存到 `mysqld-auto.cnf`，重启后仍生效，避免手工改 my.cnf；`SET PERSIST_ONLY` 只写文件不修改当前运行值；`RESET PERSIST` 清除。
- 资源组：`CREATE RESOURCE GROUP rg_batch TYPE=USER VCPU=0-1 THREAD_PRIORITY=5;` 再通过 `SET RESOURCE GROUP rg_batch FOR thread_id` 或优化器 hint `RESOURCE_GROUP(rg_batch)` 将报表/批处理线程绑定到指定 CPU 与优先级，隔离在线交易流量（需相应权限与平台支持）。

## 其他实用特性

- `SELECT ... FOR UPDATE NOWAIT`：拿不到锁立即报 3572，不等待；`SKIP LOCKED` 跳过已锁行，适合任务队列并发领取。
- `innodb_dedicated_server` 根据可用内存与磁盘自动配置缓冲池、日志容量与并发参数，适合独占部署的容器实例。
- `SET_VAR` 优化器 hint 可对单条语句临时覆盖系统变量，如 `/*+ SET_VAR(sort_buffer_size=16M) */`。
