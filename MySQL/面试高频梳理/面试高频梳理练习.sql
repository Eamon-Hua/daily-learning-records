-- 面试高频梳理练习：索引/事务/锁/优化相关变量与执行计划观察
-- dbtest49
CREATE DATABASE IF NOT EXISTS dbtest49 DEFAULT CHARACTER SET utf8mb4;
USE dbtest49;

CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	dept_id INT,
	salary DECIMAL(10,2),
	INDEX idx_dept_salary(dept_id, salary)
);
INSERT INTO emp(name,dept_id,salary) VALUES
('张三',1,12000),('李四',1,15000),('王五',2,9000),('赵六',2,8000);

-- 1. 索引相关：最左前缀 —— 用得到 / 用不到
EXPLAIN SELECT * FROM emp WHERE dept_id = 1;                 -- 用 idx_dept_salary
EXPLAIN SELECT * FROM emp WHERE salary = 12000;              -- 跳过了 dept_id，用不到索引
EXPLAIN SELECT * FROM emp WHERE dept_id = 1 AND salary = 12000; -- 两列都用

-- 2. 覆盖索引：只查索引列，Extra 出现 Using index
EXPLAIN SELECT dept_id, salary FROM emp WHERE dept_id = 1;
EXPLAIN SELECT * FROM emp WHERE dept_id = 1;                 -- 回表

-- 3. 索引失效：对列使用函数
EXPLAIN SELECT * FROM emp WHERE dept_id + 0 = 1;

-- 4. 事务隔离级别与相关变量
SHOW VARIABLES LIKE 'transaction_isolation';
SELECT @@transaction_isolation;

-- 5. 锁相关变量
SHOW VARIABLES LIKE 'innodb_lock_wait_timeout';
SHOW ENGINE INNODB STATUS;

-- 6. 优化相关：慢查询开关与阈值
SHOW VARIABLES LIKE 'slow_query_log';
SHOW VARIABLES LIKE 'long_query_time';

-- 7. 深分页 vs 游标分页
EXPLAIN SELECT * FROM emp ORDER BY id LIMIT 2, 2;   -- offset 分页
EXPLAIN SELECT * FROM emp WHERE id > 2 ORDER BY id LIMIT 2;  -- 游标分页
