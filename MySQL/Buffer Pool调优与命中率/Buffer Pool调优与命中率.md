# MySQL Buffer Pool 调优与命中率分析

记于 2026.12.23

## 结构与淘汰策略

- Buffer Pool 缓存数据页与索引页，还包含 Change Buffer、自适应哈希索引、锁信息等。
- 链表管理：free 链表管理空闲页，flush 链表管理脏页，LRU 链表管理已使用页。
- LRU 分为 young 区（默认 5/8）与 old 区（3/8）：新读入的页先插入 old 区头部（midpoint insertion），只有在 old 区停留超过 `innodb_old_blocks_time`（默认 1000ms）后再次被访问才升到 young 区头，防止全表扫描冲刷热点数据。
- young 区命中时只有访问位置在后 1/4 才移动到头部，减少链表移动开销。
- `innodb_buffer_pool_instances` 把缓冲池分成多个实例降低并发锁争用；每个实例大小至少 1GB 时才有明显效果（8.0 默认自动计算）。

## 关键参数

| 参数 | 说明 |
|---|---|
| innodb_buffer_pool_size | 缓冲池总大小，独占数据库常设为物理内存的 60%~75% |
| innodb_buffer_pool_chunk_size | 在线调整缓冲池的块粒度（默认 128MB），总大小按 chunk 倍数取整 |
| innodb_buffer_pool_instances | 实例数，8.0 默认 8（池小于 1GB 时为 1） |
| innodb_old_blocks_pct | old 区占比，默认 37（约 3/8） |
| innodb_old_blocks_time | old 区晋升 young 的最小停留毫秒数，默认 1000 |
| innodb_buffer_pool_dump_at_shutdown / load_at_startup | 停机保存热点页列表、启动预热 |

## 命中率计算

`information_schema.INNODB_BUFFER_POOL_STATS` 提供按实例统计的字段：

- `NUMBER_PAGES_GET`：逻辑读请求页数。
- `NUMBER_PAGES_READ`：从磁盘读取页数。
- `HIT_RATE`：命中率（0~1000，按千分比表示，1000 为 100%）。
- `MODIFIED_DATABASE_PAGES`：脏页数。
- `PAGES_MADE_NOT_YOUNG_RATE`：读入 old 区但未晋升 young 的页比例，可判断是否存在大量扫描污染。

命中率近似公式：`1 - SUM(NUMBER_PAGES_READ) / SUM(NUMBER_PAGES_GET)`；线上 OLTP 应保持在 99% 以上。

## 排查流程

1. 查 `SHOW ENGINE INNODB STATUS` 的 `BUFFER POOL AND MEMORY` 段看总页、空闲页与脏页比例。
2. 查 `INNODB_BUFFER_POOL_STATS` 看命中率与未晋升比例。
3. 命中率低：检查是否内存不足、全表扫描过多、或 `innodb_old_blocks_time` 过小。
4. 冷启动可 `SET GLOBAL innodb_buffer_pool_load_now = ON;` 触发预热（需已存在 dump 文件）。
