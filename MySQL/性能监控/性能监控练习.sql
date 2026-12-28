-- 性能监控练习：关键状态指标、Performance Schema 与 sys schema 视图
-- dbtest62
CREATE DATABASE IF NOT EXISTS dbtest62 DEFAULT CHARACTER SET utf8mb4;
USE dbtest62;

CREATE TABLE monitor_emp (
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(30) NOT NULL,
	dept VARCHAR(20),
	salary DECIMAL(10,2),
	INDEX idx_dept (dept)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO monitor_emp(name,dept,salary)
SELECT CONCAT('员工', seq), IF(seq % 2 = 0, '技术部', '销售部'), 8000 + seq * 10
FROM (
	SELECT ROW_NUMBER() OVER () AS seq FROM information_schema.COLUMNS LIMIT 200
) t;

-- 1. 关键状态变量与配置
SHOW GLOBAL STATUS LIKE 'Threads_connected';
SHOW GLOBAL STATUS LIKE 'Max_used_connections';
SHOW GLOBAL STATUS LIKE 'Questions';
SHOW GLOBAL STATUS LIKE 'Uptime';
SHOW GLOBAL STATUS LIKE 'Innodb_buffer_pool_read%';
SHOW GLOBAL STATUS LIKE 'Created_tmp_disk_tables';
SHOW GLOBAL STATUS LIKE 'Slow_queries';
SHOW VARIABLES LIKE 'performance_schema';
SHOW VARIABLES LIKE 'long_query_time';

-- 2. 缓冲池命中率（逻辑读与物理读）
SELECT
	@@innodb_buffer_pool_size / 1024 / 1024 AS buffer_pool_mb,
	(SELECT VARIABLE_VALUE FROM performance_schema.global_status WHERE VARIABLE_NAME='Innodb_buffer_pool_read_requests') AS logic_reads,
	(SELECT VARIABLE_VALUE FROM performance_schema.global_status WHERE VARIABLE_NAME='Innodb_buffer_pool_reads') AS disk_reads;

-- 3. Performance Schema：语句摘要聚合
SELECT DIGEST_TEXT, COUNT_STAR,
	ROUND(SUM_TIMER_WAIT/1e9, 4) AS total_sec,
	ROUND(AVG_TIMER_WAIT/1e9, 4) AS avg_sec,
	SUM_ROWS_EXAMINED
FROM performance_schema.events_statements_summary_by_digest
ORDER BY SUM_TIMER_WAIT DESC LIMIT 10;

-- 4. Performance Schema：当前线程与等待
SELECT THREAD_ID, EVENT_NAME, ROUND(TIMER_WAIT/1e9, 4) AS wait_sec
FROM performance_schema.events_waits_current
ORDER BY TIMER_WAIT DESC LIMIT 10;

-- 5. sys schema：语句分析与表统计
SELECT query, exec_count, avg_latency, max_latency, tmp_disk_tables, full_scan
FROM sys.statement_analysis ORDER BY avg_latency DESC LIMIT 10;

SELECT table_schema, table_name, rows_fetched,
	(rows_inserted + rows_updated + rows_deleted) AS rows_changed,
	io_read, io_read_latency
FROM sys.schema_table_statistics WHERE table_schema = 'dbtest62';

SELECT object_schema, object_name, index_name
FROM sys.schema_unused_indexes WHERE object_schema = 'dbtest62';

-- 6. 业务查询后再次观察语句摘要
SELECT dept, COUNT(*) AS cnt, AVG(salary) AS avg_sal
FROM monitor_emp WHERE dept = '技术部' GROUP BY dept;
EXPLAIN SELECT * FROM monitor_emp WHERE name LIKE '%员工1%';
