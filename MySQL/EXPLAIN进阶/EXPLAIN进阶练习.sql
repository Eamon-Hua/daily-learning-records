-- EXPLAIN 进阶练习：key_len、ref、filtered、Extra 的观察
-- dbtest41
USE dbtest41;

CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20) NOT NULL,
	age INT,
	dept VARCHAR(20),
	salary DOUBLE(10,2),
	KEY idx_dept_age_sal(dept, age, salary)
);
INSERT INTO emp(name, age, dept, salary)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n < 100)
SELECT CONCAT('emp', n), 20 + n % 30,
	CASE WHEN n % 3 = 0 THEN '技术部' WHEN n % 3 = 1 THEN '人事部' ELSE '财务部' END,
	4000 + n * 10
FROM seq;

CREATE TABLE dept(id INT PRIMARY KEY, name VARCHAR(20));
INSERT INTO dept VALUES(1, '技术部'), (2, '人事部'), (3, '财务部');

-- 1. 全字段概览
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND age = 25;

-- 2. key_len：联合索引只用到第一列 vs 全部列
-- utf8mb4 下 VARCHAR(20) = 20*4+2 = 82，列允许 NULL 再 +1 = 83；INT 4 + NULL 1 = 5
EXPLAIN SELECT dept, age, salary FROM emp WHERE dept = '技术部';            -- key_len 83
EXPLAIN SELECT dept, age, salary FROM emp WHERE dept = '技术部' AND age = 25; -- key_len 88

-- 3. ref：常量匹配 const
EXPLAIN SELECT * FROM emp WHERE dept = '技术部';

-- 4. filtered：有索引列过滤 + 非索引列过滤的对比
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND salary > 5000;
EXPLAIN SELECT * FROM emp WHERE name = 'emp1';   -- name 无索引，rows 大 filtered 低

-- 5. Extra：Using index（覆盖索引）vs Using where
EXPLAIN SELECT dept, age FROM emp WHERE dept = '技术部';   -- Using index
EXPLAIN SELECT name FROM emp WHERE dept = '技术部';         -- Using where（回表）

-- 6. Extra：Using filesort（排序字段无索引）
EXPLAIN SELECT * FROM emp ORDER BY name;
EXPLAIN SELECT dept, age FROM emp ORDER BY age;   -- 只走索引的部分，仍可能产生 filesort

-- 7. ICP 示例：like 后缀模糊，Extra 出现 Using index condition
EXPLAIN SELECT dept, age FROM emp WHERE dept = '技术部' AND age > 25;

-- 8. join 时 ref 显示关联字段
EXPLAIN SELECT d.name, e.name FROM dept d JOIN emp e ON d.name = e.dept;
