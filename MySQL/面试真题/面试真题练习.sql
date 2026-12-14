-- 面试真题练习：用 SQL 验证索引最左前缀、覆盖索引、事务隔离、锁、深分页等结论
-- db59
CREATE DATABASE IF NOT EXISTS db59 DEFAULT CHARACTER SET utf8mb4;
USE db59;

CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	age INT,
	dept VARCHAR(20),
	salary DECIMAL(10,2),
	INDEX idx_dept_age(dept, age)
);
INSERT INTO emp(name,age,dept,salary) VALUES
('张三',25,'技术部',12000),('李四',28,'技术部',15000),('王五',23,'销售部',9000),('赵六',30,'销售部',8000);

-- Q4 验证：最左前缀
EXPLAIN SELECT * FROM emp WHERE dept='技术部';                    -- 能用 idx_dept_age
EXPLAIN SELECT * FROM emp WHERE age=25;                           -- 跳过首列，失效
EXPLAIN SELECT * FROM emp WHERE dept='技术部' AND age=25;         -- 两列都用（key_len 更大）

-- Q3 验证：覆盖索引（只查索引列 → Using index，不回表）
EXPLAIN SELECT dept, age FROM emp WHERE dept='技术部';

-- Q8 验证：隔离级别
SELECT @@transaction_isolation;

-- Q9 验证：MVCC —— 两个事务的快照读（演示 SQL，需手动分步在两会话执行）
-- 会话1: START TRANSACTION; SELECT * FROM emp WHERE id=1;  (建立 ReadView)
-- 会话2: UPDATE emp SET salary=13000 WHERE id=1; COMMIT;
-- 会话1: SELECT * FROM emp WHERE id=1;  (可重复读下仍是旧值)

-- Q14 验证：死锁信息（SHOW ENGINE 看 LATEST DETECTED DEADLOCK）
SHOW ENGINE INNODB STATUS;

-- Q15 验证：type 等级
EXPLAIN SELECT * FROM emp WHERE id=1;                 -- const（主键等值）
EXPLAIN SELECT * FROM emp WHERE dept='技术部';        -- ref（普通索引等值）

-- Q16 验证：深分页 vs 游标分页
-- 先用递归 CTE 造 1000 行观察分页
INSERT INTO emp(name,age,dept,salary)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n<1000)
SELECT CONCAT('员工',n), 20+n%30, CONCAT('部门',n%4), 5000+n FROM seq;
EXPLAIN SELECT * FROM emp ORDER BY id LIMIT 900,10;          -- offset 深分页
EXPLAIN SELECT * FROM emp WHERE id>900 ORDER BY id LIMIT 10; -- 游标分页，走主键范围

-- Q17 验证：COUNT 用法
SELECT COUNT(*) AS 总行数, COUNT(dept) AS 部门非空数, COUNT(1) AS 计数1 FROM emp;
