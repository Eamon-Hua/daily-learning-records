-- 调优参数练习：缓冲池、连接数、刷盘策略、慢查询等参数查看
-- dbtest53
CREATE DATABASE IF NOT EXISTS dbtest53 DEFAULT CHARACTER SET utf8mb4;
USE dbtest53;

-- 1. InnoDB 缓冲池大小与实例数
SHOW VARIABLES LIKE 'innodb_buffer_pool_size';
SHOW VARIABLES LIKE 'innodb_buffer_pool_instances';

-- 2. 缓冲池命中率相关状态（reads 远小于 read_requests 则命中率高）
SHOW GLOBAL STATUS LIKE 'Innodb_buffer_pool_read%';

-- 3. 连接数：最大连接、当前连接、历史峰值
SHOW GLOBAL VARIABLES LIKE 'max_connections';
SHOW GLOBAL STATUS LIKE 'Threads_connected';
SHOW GLOBAL STATUS LIKE 'Max_used_connections';
SHOW GLOBAL VARIABLES LIKE 'wait_timeout';

-- 4. 刷盘策略（持久性相关）
SHOW VARIABLES LIKE 'innodb_flush_log_at_trx_commit';
SHOW VARIABLES LIKE 'sync_binlog';

-- 5. 会话级缓存
SHOW VARIABLES LIKE 'sort_buffer_size';
SHOW VARIABLES LIKE 'join_buffer_size';
SHOW VARIABLES LIKE 'tmp_table_size';

-- 6. 慢查询配置
SHOW VARIABLES LIKE 'long_query_time';
SHOW VARIABLES LIKE 'slow_query_log';

-- 7. 表缓存与打开表
SHOW VARIABLES LIKE 'table_open_cache';
SHOW GLOBAL STATUS LIKE 'Open_tables';

-- 8. 动态修改示例（改新连接的会话值，演示用）
SET SESSION sort_buffer_size = 262144;
SHOW SESSION VARIABLES LIKE 'sort_buffer_size';
