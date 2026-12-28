-- 常见故障排查练习：连接与线程、长事务、锁等待、从库状态、慢语句诊断
-- dbtest63
CREATE DATABASE IF NOT EXISTS dbtest63 DEFAULT CHARACTER SET utf8mb4;
USE dbtest63;

CREATE TABLE fault_emp (
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(30) NOT NULL,
	dept VARCHAR(20),
	salary DECIMAL(10,2),
	INDEX idx_dept (dept)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO fault_emp(name,dept,salary) VALUES
('张三','技术部',12000),('李四','技术部',15000),('王五','销售部',9000);

-- 1. 连接数耗尽排查
SHOW VARIABLES LIKE 'max_connections';
SHOW GLOBAL STATUS LIKE 'Threads_connected';
SHOW GLOBAL STATUS LIKE 'Max_used_connections';
SHOW GLOBAL STATUS LIKE 'Aborted_connects';
SELECT ID, USER, HOST, COMMAND, TIME, STATE, LEFT(INFO, 60) AS sql_text
FROM information_schema.PROCESSLIST ORDER BY TIME DESC LIMIT 10;

-- 2. 模拟一个长事务并观察 INNODB_TRX（单会话演示）
START TRANSACTION;
UPDATE fault_emp SET salary = salary + 100 WHERE id = 1;
SELECT trx_id, trx_state, trx_started, trx_rows_locked, trx_rows_modified,
	LEFT(trx_query, 60) AS trx_query
FROM information_schema.INNODB_TRX;
COMMIT;

-- 3. 锁等待关系（无阻塞时返回空集）
SELECT * FROM sys.innodb_lock_waits;
SELECT * FROM performance_schema.data_lock_waits;

-- 4. 慢查询与全表扫描语句诊断
SHOW VARIABLES LIKE 'long_query_time';
SHOW GLOBAL STATUS LIKE 'Slow_queries';
SELECT query, exec_count, avg_latency, rows_examined_avg, full_scan
FROM sys.statement_analysis ORDER BY total_latency DESC LIMIT 10;

SELECT query, exec_count, rows_examined_avg, no_index_used_count, no_index_used_pct
FROM sys.statements_with_full_table_scans LIMIT 10;

-- 5. 全表扫描样例与加索引后的对比
EXPLAIN SELECT * FROM fault_emp WHERE name = '张三';
ALTER TABLE fault_emp ADD INDEX idx_name (name);
EXPLAIN SELECT * FROM fault_emp WHERE name = '张三';

-- 6. 从库复制状态（单机实例返回空集，用于确认命令与字段）
SHOW REPLICA STATUS\G
