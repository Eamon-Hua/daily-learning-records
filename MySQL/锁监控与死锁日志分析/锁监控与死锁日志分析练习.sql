-- 锁监控与死锁日志分析练习：查看当前锁记录、等待关系与 InnoDB 事务段
-- dbtest84
CREATE DATABASE IF NOT EXISTS dbtest84 DEFAULT CHARACTER SET utf8mb4;
USE dbtest84;

CREATE TABLE lock_account (
	id INT PRIMARY KEY,
	account_no VARCHAR(30) NOT NULL,
	balance DECIMAL(12,2) NOT NULL,
	KEY idx_account_no (account_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO lock_account(id,account_no,balance) VALUES (1,'A001',1000.00),(2,'A002',2000.00),(3,'A003',3000.00);

-- 1. 查看锁等待超时与死锁检测参数
SHOW VARIABLES LIKE 'innodb_lock_wait_timeout';
SHOW VARIABLES LIKE 'innodb_deadlock_detect';
SHOW VARIABLES LIKE 'transaction_isolation';

-- 2. 事务内执行当前读，产生记录锁并观察 data_locks（单连接即可看到 GRANTED 记录）
START TRANSACTION;
UPDATE lock_account SET balance = balance - 100 WHERE id = 1;
SELECT THREAD_ID, OBJECT_SCHEMA, OBJECT_NAME, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_STATUS, LOCK_DATA
FROM performance_schema.data_locks WHERE OBJECT_SCHEMA = 'dbtest84' ORDER BY THREAD_ID, LOCK_STATUS;

-- 3. 查询锁等待关系（无并发阻塞时为空集）
SELECT REQUESTING_ENGINE_TRANSACTION_ID, REQUESTING_ENGINE_LOCK_ID, BLOCKING_ENGINE_TRANSACTION_ID
FROM performance_schema.data_lock_waits;
COMMIT;

-- 4. 查看元数据锁与 InnoDB TRANSACTIONS 段
SELECT OBJECT_TYPE, OBJECT_SCHEMA, OBJECT_NAME, LOCK_TYPE, LOCK_STATUS
FROM performance_schema.metadata_locks WHERE OBJECT_SCHEMA = 'dbtest84';
SHOW ENGINE INNODB STATUS\G

-- 5. 固定顺序更新，避免循环等待
START TRANSACTION;
UPDATE lock_account SET balance = balance - 50 WHERE id IN (1, 2, 3) ORDER BY id;
COMMIT;
SELECT id, balance FROM lock_account ORDER BY id;
