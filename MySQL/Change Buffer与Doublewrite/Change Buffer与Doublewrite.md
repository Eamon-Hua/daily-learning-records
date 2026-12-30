# MySQL Change Buffer 与 Doublewrite 机制

记于 2026.12.22

## Change Buffer

- Change Buffer 是 InnoDB 缓冲池中用于缓存二级索引页变更的内存区域，目标是把随机写磁盘合并为顺序写，减少二级索引的随机 IO。
- 更新非唯一二级索引时，若目标索引页不在缓冲池，InnoDB 不立即从磁盘读入该页，而是把修改记录到 Change Buffer，并标记该二级索引页待合并。
- 唯一索引必须立即读取索引页做唯一性校验，无法利用 Change Buffer，因此写频繁且查询不热的列上，非唯一二级索引写入成本更低。
- 合并（merge）触发时机：该索引页被读到缓冲池时、后台 master 线程定期合并、数据库正常关闭时。
- 适用场景：写多读少、二级索引较多、索引页更新后不会马上被查询的业务（如日志流水）；反之若写完立刻读，读操作触发读盘加合并，收益消失。
- 参数：`innodb_change_buffer_max_size` 占缓冲池百分比（默认 25，最大 50）；`innodb_change_buffering` 控制缓存的操作类型（all/none/inserts/deletes/purges/updates）。

## Doublewrite

- 解决 partial page write：InnoDB 页 16KB，操作系统页通常 4KB，刷盘过程中宕机可能只写入部分 4KB 块，导致页损坏且 redo 无法基于损坏页重放。
- 刷盘流程：先把一批脏页顺序写入双写缓冲区（Doublewrite File，2MB 一批），`fsync` 完成后再把各页离散写入表空间文件并 `fsync`。
- 崩溃恢复时若表空间页校验失败，从双写缓冲区找到该页副本覆盖恢复，再应用 redo。
- 参数 `innodb_doublewrite` 控制开关（8.0 默认 ON），生产环境关闭会失去页损坏保护；文件系统或存储硬件本身具备原子写能力时才考虑关闭。

## 刷盘协同

- redo 采用 WAL：事务提交时先写 redo log 并刷盘，数据页可延迟刷；脏页最终写表空间时依赖 Doublewrite 保证完整性。
- Change Buffer 本身也持久化到系统表空间的 ibdata 中，并在 redo 中记录变更，崩溃后可恢复。

## 观测方式

- `SHOW GLOBAL STATUS LIKE 'Innodb_ibuf%'` 查看 Change Buffer 插入与合并次数。
- `SHOW GLOBAL STATUS LIKE 'Innodb_dblwr%'` 查看双写写入次数。
- `SHOW ENGINE INNODB STATUS` 的 `INSERT BUFFER AND ADAPTIVE HASH INDEX` 段显示当前 change buffer 大小与合并活动。
