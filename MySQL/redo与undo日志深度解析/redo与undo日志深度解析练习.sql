-- redo 与 undo 日志练习：查看刷盘策略、InnoDB LOG 段、长事务与回滚验证
-- dbtest75
CREATE DATABASE IF NOT EXISTS dbtest75 DEFAULT CHARACTER SET utf8mb4;
USE dbtest75;

CREATE TABLE trx_log_demo (
	id INT PRIMARY KEY AUTO_INCREMENT,
	account VARCHAR(30) NOT NULL,
	balance DECIMAL(12,2) NOT NULL,
	KEY idx_account (account)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO trx_log_demo(account,balance) VALUES ('A',1000.00),('B',1000.00);

-- 1. 查看 redo、binlog 与 undo 相关参数
SHOW VARIABLES LIKE 'innodb_flush_log_at_trx_commit';
SHOW VARIABLES LIKE 'innodb_redo_log_capacity';
SHOW VARIABLES LIKE 'sync_binlog';
SHOW VARIABLES LIKE 'innodb_undo%';

-- 2. 查看撤销表空间
SELECT SPACE, NAME, SPACE_TYPE
FROM information_schema.INNODB_TABLESPACES WHERE NAME LIKE 'undo%' ORDER BY NAME;

-- 3. 事务回滚：UPDATE 写入 redo/undo，回滚后由 undo 恢复原值
START TRANSACTION;
UPDATE trx_log_demo SET balance = balance - 200 WHERE account = 'A';
UPDATE trx_log_demo SET balance = balance + 200 WHERE account = 'B';
SELECT account, balance FROM trx_log_demo ORDER BY account;
ROLLBACK;
SELECT account, balance FROM trx_log_demo ORDER BY account;

-- 4. 提交事务并观察活跃事务列表
START TRANSACTION;
UPDATE trx_log_demo SET balance = balance + 100 WHERE account = 'A';
SELECT trx_id, trx_state, trx_started, trx_mysql_thread_id
FROM information_schema.INNODB_TRX ORDER BY trx_started;
COMMIT;

-- 5. 查看 InnoDB 状态中的 LOG 段（LSN 与 checkpoint）
SHOW ENGINE INNODB STATUS\G
