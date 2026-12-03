-- 覆盖索引与回表练习：聚簇/二级索引、Using index、最左前缀
-- dbtest42
USE dbtest42;

CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20) NOT NULL,
	age INT,
	dept VARCHAR(20),
	salary DOUBLE(10,2),
	KEY idx_name(name),
	KEY idx_dept_age_sal(dept, age, salary)
);
INSERT INTO emp(name, age, dept, salary)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n < 100)
SELECT CONCAT('emp', n), 20 + n % 30,
	CASE WHEN n % 3 = 0 THEN '技术部' WHEN n % 3 = 1 THEN '人事部' ELSE '财务部' END,
	4000 + n * 10
FROM seq;

-- 1. 回表：SELECT * 需要索引外的列，Extra 没有 Using index
EXPLAIN SELECT * FROM emp WHERE name = 'emp1';

-- 2. 覆盖索引：只查 name 和 id，索引里都有，Extra = Using index
EXPLAIN SELECT id, name FROM emp WHERE name = 'emp1';
EXPLAIN SELECT name FROM emp WHERE name = 'emp1';

-- 3. 覆盖索引：联合索引覆盖 dept/age/salary 三列
EXPLAIN SELECT dept, age, salary FROM emp WHERE dept = '技术部';

-- 4. 最左前缀：不同条件用到的索引长度
EXPLAIN SELECT * FROM emp WHERE dept = '技术部';                        -- 用上 dept
EXPLAIN SELECT * FROM emp WHERE age = 25;                               -- 索引用不上
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND age = 25;            -- dept+age
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND salary > 5000;       -- 只用 dept，salary 跳过了 age

-- 5. 范围条件右边的列不能用于定位
EXPLAIN SELECT dept, age, salary FROM emp WHERE dept = '技术部' AND age > 25 AND salary = 5000;

-- 6. ICP 观察：key_len 用两列，Extra 出现 Using index condition
EXPLAIN SELECT dept, age, salary FROM emp WHERE dept = '技术部' AND age > 25;

-- 7. 覆盖索引验证：强制走 idx_dept_age_sal，比较有无 Using index
EXPLAIN SELECT /*+ INDEX(emp idx_dept_age_sal) */ dept, age FROM emp WHERE dept = '人事部';
