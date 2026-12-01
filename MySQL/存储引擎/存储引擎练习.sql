-- 存储引擎练习：引擎查看、InnoDB 行锁与事务、对比 MyISAM
-- dbtest35
USE dbtest35;

-- 1. 查看支持的引擎与默认引擎
SHOW ENGINES;
SHOW VARIABLES LIKE 'default_storage_engine';

-- 2. 建表指定引擎，改引擎
CREATE TABLE emp_innodb(
	id INT PRIMARY KEY AUTO_INCREMENT,
	ename VARCHAR(15) NOT NULL,
	salary DOUBLE(10,2),
	KEY idx_salary(salary)
) ENGINE = InnoDB;

CREATE TABLE emp_myisam(
	id INT PRIMARY KEY AUTO_INCREMENT,
	ename VARCHAR(15) NOT NULL
) ENGINE = MyISAM;

SHOW TABLE STATUS WHERE Name IN ('emp_innodb', 'emp_myisam');
SHOW CREATE TABLE emp_innodb;

-- MyISAM 不支持事务与行锁：显式声明引擎即可，这里改回 innodb 演示行锁
ALTER TABLE emp_myisam ENGINE = InnoDB;

INSERT INTO emp_innodb(ename, salary) VALUES('张三', 5000),('李四', 8000),('王五', 12000);

-- 3. 行锁：走索引的 UPDATE 只锁命中行（单会话环境下语句顺序执行，语句给出）
START TRANSACTION;
UPDATE emp_innodb SET salary = salary + 100 WHERE id = 1;   -- 主键等值，Record Lock
COMMIT;

-- 4. 无索引 WHERE 升级为逐行加锁：salary 有索引，删掉演示无索引列
CREATE TABLE emp_no_idx(
	id INT PRIMARY KEY,
	dept VARCHAR(10),
	salary DOUBLE(10,2)
);
INSERT INTO emp_no_idx VALUES(1,'a',5000),(2,'b',6000);
-- 无索引列条件加锁（另一会话会阻塞）：
-- START TRANSACTION;
-- UPDATE emp_no_idx SET salary = salary + 1 WHERE dept = 'a';   -- dept 无索引，全表行锁
-- COMMIT;

-- 5. 事务的原子性：rollback 回到起始状态
START TRANSACTION;
UPDATE emp_innodb SET salary = 0 WHERE id = 1;
SELECT id, salary FROM emp_innodb WHERE id = 1;   -- 本事务内看到 0
ROLLBACK;
SELECT id, salary FROM emp_innodb WHERE id = 1;   -- 回滚后恢复 5100

-- 6. 隔离级别查看
SELECT @@transaction_isolation;
