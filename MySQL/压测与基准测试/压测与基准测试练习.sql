-- 压测与基准测试练习：样本数据生成、语句耗时统计摘要与热点 SQL 归因
-- dbtest85
CREATE DATABASE IF NOT EXISTS dbtest85 DEFAULT CHARACTER SET utf8mb4;
USE dbtest85;

CREATE TABLE bench_order (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	user_id BIGINT UNSIGNED NOT NULL,
	amount DECIMAL(10,2) NOT NULL,
	status TINYINT NOT NULL DEFAULT 0,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO bench_order(user_id,amount,status)
SELECT n % 1000, ROUND((n % 500) * 1.31, 2), n % 4
FROM (SELECT ROW_NUMBER() OVER () AS n FROM information_schema.COLUMNS LIMIT 2000) s;

-- 1. 基准点查与范围查询（EXPLAIN 核对 type/key/rows）
EXPLAIN SELECT id, amount FROM bench_order WHERE user_id = 42 AND status = 1 LIMIT 20;
SELECT id, amount FROM bench_order WHERE user_id = 42 AND status = 1 LIMIT 20;
SELECT status, COUNT(*) AS cnt, SUM(amount) AS total FROM bench_order GROUP BY status;

-- 2. 语句耗时与扫描行数摘要（performance_schema 真实列）
SELECT LEFT(DIGEST_TEXT, 80) AS sql_sample, COUNT_STAR,
	ROUND(SUM_TIMER_WAIT / 1000000000000, 4) AS total_sec,
	ROUND(AVG_TIMER_WAIT / 1000000000, 4) AS avg_ms,
	SUM_ROWS_EXAMINED, SUM_CREATED_TMP_DISK_TABLES
FROM performance_schema.events_statements_summary_by_digest
WHERE SCHEMA_NAME = 'dbtest85'
ORDER BY SUM_TIMER_WAIT DESC LIMIT 10;

-- 3. 资源与吞吐相关状态变量基线
SHOW GLOBAL STATUS LIKE 'Threads_running';
SHOW GLOBAL STATUS LIKE 'Questions';
SHOW GLOBAL STATUS LIKE 'Innodb_buffer_pool_reads';
SHOW GLOBAL STATUS LIKE 'Created_tmp_disk_tables';
SHOW GLOBAL STATUS LIKE 'Innodb_row_lock_waits';

-- 4. 索引选择性估算：区分度越高，点查过滤效果越好
SELECT COUNT(DISTINCT user_id) AS distinct_users, COUNT(*) AS total_rows,
	ROUND(COUNT(DISTINCT user_id) / COUNT(*), 4) AS selectivity
FROM bench_order;
