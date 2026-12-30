-- 连接与线程池管理练习：连接参数、连接分布统计、活跃事务与状态指标
-- dbtest83
CREATE DATABASE IF NOT EXISTS dbtest83 DEFAULT CHARACTER SET utf8mb4;
USE dbtest83;

CREATE TABLE conn_log (
	id INT PRIMARY KEY AUTO_INCREMENT,
	user_name VARCHAR(30) NOT NULL,
	action VARCHAR(30) NOT NULL,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO conn_log(user_name,action) VALUES ('app_rw','SELECT'),('app_ro','SELECT'),('app_rw','UPDATE');

-- 1. 查看连接与线程相关参数
SHOW VARIABLES LIKE 'max_connections';
SHOW VARIABLES LIKE 'max_user_connections';
SHOW VARIABLES LIKE 'wait_timeout';
SHOW VARIABLES LIKE 'interactive_timeout';
SHOW VARIABLES LIKE 'thread_cache_size';
SHOW VARIABLES LIKE 'back_log';

-- 2. 查看连接与线程状态指标
SHOW GLOBAL STATUS LIKE 'Threads_%';
SHOW GLOBAL STATUS LIKE 'Max_used_connections';
SHOW GLOBAL STATUS LIKE 'Aborted_connects';
SHOW GLOBAL STATUS LIKE 'Connection_errors%';

-- 3. 按用户与命令统计当前连接分布
SELECT `USER`, COMMAND, COUNT(*) AS conn_cnt, MAX(TIME) AS max_idle_or_run_sec
FROM information_schema.PROCESSLIST GROUP BY `USER`, COMMAND ORDER BY conn_cnt DESC;

-- 4. 查看服务线程状态与当前执行语句
SELECT THREAD_ID, PROCESSLIST_USER, PROCESSLIST_HOST, PROCESSLIST_COMMAND, PROCESSLIST_STATE, PROCESSLIST_TIME
FROM performance_schema.threads WHERE TYPE = 'FOREGROUND' ORDER BY THREAD_ID;

-- 5. 查看活跃 InnoDB 事务及其 MySQL 线程 ID（用于必要时 KILL）
SELECT trx_id, trx_state, trx_started, trx_mysql_thread_id, trx_query
FROM information_schema.INNODB_TRX ORDER BY trx_started;

-- 6. 用户级连接数限制示例（创建受限账号并查看授权）
CREATE USER IF NOT EXISTS 'conn_limited'@'localhost' IDENTIFIED BY 'TmpPass_123' WITH MAX_USER_CONNECTIONS 2;
SHOW GRANTS FOR 'conn_limited'@'localhost';
