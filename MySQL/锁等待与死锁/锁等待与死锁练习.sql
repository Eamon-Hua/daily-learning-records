-- 锁等待与死锁排查练习：锁信息、死锁状态、锁等待参数
-- dbtest52
CREATE DATABASE IF NOT EXISTS dbtest52 DEFAULT CHARACTER SET utf8mb4;
USE dbtest52;

CREATE TABLE account(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	balance DECIMAL(10,2)
) ENGINE=InnoDB;
INSERT INTO account(name,balance) VALUES('甲',1000),('乙',2000),('丙',3000);

-- 1. 锁等待超时参数、死锁检测开关
SHOW VARIABLES LIKE 'innodb_lock_wait_timeout';
SHOW VARIABLES LIKE 'innodb_deadlock_detect';

-- 2. 用 FOR UPDATE 显式加 X 锁（-row 级），模拟并发转账场景
-- 会话1: START TRANSACTION; SELECT * FROM account WHERE id=1 FOR UPDATE;
-- 会话2: START TRANSACTION; SELECT * FROM account WHERE id=2 FOR UPDATE;
-- 两会话再交叉更新对方行 → 死锁

START TRANSACTION;
SELECT * FROM account WHERE id = 1 FOR UPDATE;   -- 持 id=1 的 X 锁
SELECT * FROM account WHERE id = 2 FOR UPDATE;   -- 再锁 id=2
UPDATE account SET balance = balance - 100 WHERE id = 1;
UPDATE account SET balance = balance + 100 WHERE id = 2;
COMMIT;

-- 3. 当前活跃事务
SELECT * FROM information_schema.INNODB_TRX;

-- 4. 当前的锁（8.0 用 performance_schema）
SELECT ENGINE_TRANSACTION_ID, OBJECT_NAME, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_STATUS
FROM performance_schema.data_locks;

-- 5. 锁等待关系（有等待时才有行）
SELECT * FROM performance_schema.data_lock_waits;

-- 6. InnoDB 状态：含最近一次死锁信息 LATEST DETECTED DEADLOCK
SHOW ENGINE INNODB STATUS;

SELECT * FROM account ORDER BY id;
