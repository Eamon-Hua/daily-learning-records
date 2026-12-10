-- 事务日志练习：redo 刷盘策略、binlog 格式与事件
-- dbtest51
CREATE DATABASE IF NOT EXISTS dbtest51 DEFAULT CHARACTER SET utf8mb4;
USE dbtest51;

CREATE TABLE t_order(
	id INT PRIMARY KEY AUTO_INCREMENT,
	amount DECIMAL(10,2),
	create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 1. redo log 刷盘策略（1=每次提交刷盘最安全）
SHOW VARIABLES LIKE 'innodb_flush_log_at_trx_commit';
SHOW VARIABLES LIKE 'innodb_redo_log_capacity';

-- 2. binlog 格式（8.0 默认 ROW）
SHOW VARIABLES LIKE 'log_bin';
SHOW VARIABLES LIKE 'binlog_format';
SHOW VARIABLES LIKE 'sync_binlog';

-- 3. binlog 文件与当前位置
SHOW BINARY LOGS;
SHOW MASTER STATUS;

-- 4. 产生 redo + binlog：一个事务内多条修改
START TRANSACTION;
INSERT INTO t_order(amount) VALUES(100),(200);
UPDATE t_order SET amount = amount + 10 WHERE id = 1;
COMMIT;

-- 5. 查看 binlog 事件（ROW 格式记录行级变更）
SHOW BINLOG EVENTS;

-- 6. 确认数据已落库（redo 保证持久性）
SELECT * FROM t_order ORDER BY id;
