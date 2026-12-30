# MySQL SQL 审核与上线规范

记于 2026.12.29

## 上线前检查项

- 执行计划：核对 type（避免 ALL）、key、key_len、rows、Extra（避免 Using temporary 与落盘 filesort），估算扫描行数与返回行数之比。
- 影响范围：UPDATE/DELETE 必须带索引条件并先用 SELECT 统计命中行数，无 WHERE 或条件无索引禁止直接执行。
- 锁范围：InnoDB 当前读按索引条件加记录锁/间隙锁/临键锁；无索引会升级为全表锁；大事务延长锁持有时间。
- 字段与索引：字段类型与排序规则一致，避免隐式转换导致索引失效；新建索引评估写入放大与磁盘占用，删除冗余索引。
- 兼容性：新增列提供默认值，旧版本应用不依赖新列；删列、改类型、改非空约束需分阶段发布（先停止读写 -> 迁移 -> 上线）。

## DDL 变更方式

- Online DDL：`ALTER TABLE ... ALGORITHM=INPLACE, LOCK=NONE` 允许 DDL 期间并发读写；`INSTANT` 仅修改元数据（如末尾加列），几乎瞬时完成。
- 并非所有 DDL 都支持 LOCK=NONE：修改列类型、删除主键、重建全文索引等可能触发表拷贝（ALGORITHM=COPY）并阻塞写入。
- 大表变更常用 gh-ost / pt-online-schema-change：创建影子表 -> 增量 binlog 追平 -> 校验 -> 原子换表；gh-ost 通过 binlog 订阅避免触发器开销。
- DDL 避开业务高峰，设置 `lock_wait_timeout` 与 `innodb_online_alter_log_max_size`，提前评估磁盘剩余空间（至少为表大小 1~2 倍）。

## 批量 DML 规范

- 大批量更新/删除按主键分批（每批 1000~5000 行），批间 sleep 控制主从延迟与 undo 增长。
- 控制单事务行数与时长，避免长事务阻塞 purge 与产生大量锁。
- 归档删除优先按时间范围分区后 DROP/TRUNCATE 分区，替代大范围 DELETE。

## 审核流程与工具

- 工具：goInception、Yearning、Archery 做 SQL 上线审核、执行留痕与回滚脚本归档。
- 流程：开发环境验证 -> 审核规则拦截（无 LIMIT 的 DELETE、SELECT *、无主键表、高危 DDL）-> 预发压测 -> 灰度执行 -> 观察慢日志/主从延迟/错误率 -> 全量。
- 每次变更附带回滚方案；回滚脚本在变更前准备并验证可执行性。
