-- 事务隔离实现练习：隔离级别、ReadView 可见性、当前读与锁范围
-- dbtest64
CREATE DATABASE IF NOT EXISTS dbtest64 DEFAULT CHARACTER SET utf8mb4;
USE dbtest64;

CREATE TABLE iso_account (
	id INT PRIMARY KEY,
	name VARCHAR(20) NOT NULL,
	balance INT NOT NULL,
	version INT NOT NULL DEFAULT 0,
	INDEX idx_balance (balance)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO iso_account(id,name,balance) VALUES
(10,'张三',1000),(20,'李四',2000),(30,'王五',3000);

-- 1. 默认隔离级别与当前会话隔离级别
SELECT @@transaction_isolation AS global_default, @@session.transaction_isolation AS session_level;
SHOW VARIABLES LIKE 'transaction_isolation';

-- 2. RC 与 RR 下的快照读（单会话分次执行可观察差异）
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
SELECT @@session.transaction_isolation;
START TRANSACTION;
SELECT * FROM iso_account WHERE id = 10;
COMMIT;

SET SESSION TRANSACTION ISOLATION LEVEL REPEATABLE READ;
SELECT @@session.transaction_isolation;
START TRANSACTION;
SELECT * FROM iso_account WHERE id = 10;
COMMIT;

-- 3. 乐观锁：版本号条件更新（避免丢失更新）
UPDATE iso_account SET balance = balance - 100, version = version + 1
WHERE id = 10 AND version = 0 AND balance >= 100;
SELECT ROW_COUNT() AS affected_rows;   -- 1 表示成功，0 表示版本冲突
SELECT * FROM iso_account WHERE id = 10;

-- 重复执行同一版本条件会失败（version 已变为 1）
UPDATE iso_account SET balance = balance - 100, version = version + 1
WHERE id = 10 AND version = 0;
SELECT ROW_COUNT() AS affected_rows_retry;

-- 4. 当前读与锁范围观察
START TRANSACTION;
SELECT * FROM iso_account WHERE id = 20 FOR UPDATE;
SELECT ENGINE_TRANSACTION_ID, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks;
COMMIT;

-- 5. 范围查询的临键锁（RR 下范围条件）
START TRANSACTION;
SELECT * FROM iso_account WHERE balance >= 2000 FOR UPDATE;
SELECT INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks;
COMMIT;

-- 6. 查看当前事务与锁等待
SELECT trx_id, trx_state, trx_isolation_level FROM information_schema.INNODB_TRX;
SELECT * FROM sys.innodb_lock_waits;
