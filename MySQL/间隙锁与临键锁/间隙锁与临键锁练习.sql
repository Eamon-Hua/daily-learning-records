-- 间隙锁与临键锁练习：加锁规则、data_locks 观察、RC 下无间隙锁
-- dbtest38
USE dbtest38;

CREATE TABLE t_lock(
	id INT PRIMARY KEY,
	age INT NOT NULL,
	KEY idx_age(age)
);
INSERT INTO t_lock VALUES(10, 10), (20, 20), (30, 30), (40, 40);

-- 1. 查看当前隔离级别
SELECT @@transaction_isolation;

-- 2. 唯一索引等值命中：只锁 id=20 一条记录
START TRANSACTION;
SELECT * FROM t_lock WHERE id = 20 FOR UPDATE;
SELECT ENGINE_TRANSACTION_ID, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks WHERE OBJECT_NAME = 't_lock';
ROLLBACK;

-- 3. 非唯一索引等值命中：锁住命中记录的 Next-Key Lock
START TRANSACTION;
SELECT * FROM t_lock WHERE age = 20 FOR UPDATE;
SELECT ENGINE_TRANSACTION_ID, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks WHERE OBJECT_NAME = 't_lock';
ROLLBACK;

-- 4. 等值未命中：gap 锁（X,GAP），锁住查询值所处的间隙
START TRANSACTION;
SELECT * FROM t_lock WHERE age = 25 FOR UPDATE;
SELECT ENGINE_TRANSACTION_ID, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks WHERE OBJECT_NAME = 't_lock';
ROLLBACK;

-- 5. 范围查询：多条记录的 Next-Key Lock
START TRANSACTION;
SELECT * FROM t_lock WHERE age >= 20 AND age < 40 FOR UPDATE;
SELECT ENGINE_TRANSACTION_ID, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks WHERE OBJECT_NAME = 't_lock';
ROLLBACK;

-- 6. 无索引列：逐行加锁（演示表）
CREATE TABLE t_no_idx(id INT PRIMARY KEY, name VARCHAR(10));
INSERT INTO t_no_idx VALUES(1, 'a'), (2, 'b');
START TRANSACTION;
UPDATE t_no_idx SET name = 'x' WHERE name = 'a';   -- name 无索引，全部记录加锁
SELECT INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks WHERE OBJECT_NAME = 't_no_idx';
ROLLBACK;

-- 7. 降为 RC 隔离级别后，普通范围查询没有 Gap Lock（不含外键约束场景）
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;
START TRANSACTION;
SELECT * FROM t_lock WHERE age >= 20 AND age < 40 FOR UPDATE;
SELECT ENGINE_TRANSACTION_ID, INDEX_NAME, LOCK_TYPE, LOCK_MODE, LOCK_DATA
FROM performance_schema.data_locks WHERE OBJECT_NAME = 't_lock';
ROLLBACK;
SET SESSION TRANSACTION ISOLATION LEVEL REPEATABLE READ;
