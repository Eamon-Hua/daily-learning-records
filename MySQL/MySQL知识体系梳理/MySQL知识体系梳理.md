# MySQL 课程复盘：核心知识点整理与查漏补缺

记于 2026.12.18

## 知识体系总览

```
MySQL
├── SQL 与查询
│   ├── DDL / DML / DCL / TCL
│   ├── 多表 JOIN、子查询、UNION、聚合与 GROUP BY
│   ├── 窗口函数、CTE（含递归）、JSON 类型
│   └── 视图、存储过程、存储函数、触发器、事件、游标、流程控制
├── 索引与优化
│   ├── B+Tree 结构、聚簇索引与二级索引、回表与覆盖索引
│   ├── 普通/唯一/联合/全文/前缀索引
│   ├── EXPLAIN（type/key/key_len/rows/Extra）、key_len 计算
│   ├── ICP、MRR、自适应哈希、索引失效场景
│   └── 分页优化、filesort 优化、SQL 改写
├── 事务与并发
│   ├── ACID、隔离级别、MVCC（隐藏列/undo/ReadView）
│   ├── 锁类型（共享/排他、意向锁、记录/间隙/临键/插入意向）
│   ├── 锁等待与死锁排查、乐观锁与悲观锁
│   └── 事务日志（redo/undo/binlog、两阶段提交）
├── 存储与引擎
│   ├── InnoDB 内存与磁盘结构、行格式与页、Change Buffer、Doublewrite
│   ├── InnoDB vs MyISAM、事务与锁粒度差异
│   └── 库表设计规范、范式与冗余、字段类型与字符集
├── 高可用与扩展
│   ├── 主从复制（binlog 三线程、GTID、主从延迟、读写分离）
│   ├── 分库分表（垂直/水平、分片键、Sharding-JDBC）
│   └── 高可用切换、MGR / InnoDB Cluster
├── 运维与安全
│   ├── 备份恢复（全量/增量、mysqldump、xtrabackup、PITR）
│   ├── 数据迁移（逻辑/物理、跨版本）、导入导出
│   ├── 慢查询日志、Performance Schema、sys schema、监控指标
│   ├── 故障排查（连接数耗尽、慢查询暴涨、死锁、主从延迟）
│   ├── 调优参数（缓冲池、日志刷盘、连接、临时表）
│   └── 权限管理、SQL 注入防范、最小权限、审计
└── 实战
    ├── 多表联查与窗口函数、执行计划实战
    ├── 慢 SQL 案例、面试冲刺与真题
    └── SSM / SpringBoot 项目中的数据访问层
```

## 查漏补缺核对清单

| 检查项 | 判定方式 |
|---|---|
| 每张表有主键且使用 InnoDB、utf8mb4 | 查 information_schema.TABLES / COLUMNS |
| 高频查询有合适联合索引，无冗余重复索引 | EXPLAIN + sys.schema_unused_indexes |
| 金额用 DECIMAL，时间用 DATETIME，字段尽量 NOT NULL | 查表结构定义 |
| 事务范围短小，更新带索引条件，避免锁扩大 | 查慢日志与 data_locks |
| 缓冲池命中率 > 95%，无大量磁盘临时表 | SHOW GLOBAL STATUS |
| 备份策略包含全量 + binlog，且做过恢复演练 | 备份计划与演练记录 |
| 应用账号为最小权限，host 受限 | SHOW GRANTS / mysql.user |
| 慢查询日志开启且定期分析 | slow_query_log、sys.statement_analysis |
| 主从延迟在阈值内，复制无报错 | SHOW REPLICA STATUS |
| 真实执行计划无全表扫描与 filesort 落盘 | EXPLAIN / sys.statements_with_temp_tables |

## 元数据采集 SQL

```sql
SELECT TABLE_SCHEMA, TABLE_NAME, ENGINE, TABLE_ROWS, TABLE_COLLATION
FROM information_schema.TABLES
WHERE TABLE_SCHEMA NOT IN ('mysql','information_schema','performance_schema','sys');

SELECT TABLE_NAME, INDEX_NAME, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS cols
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'db_app'
GROUP BY TABLE_NAME, INDEX_NAME;
```
