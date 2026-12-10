-- 执行计划实战练习：type 等级、索引选择、Using filesort 优化
-- dbtest50
CREATE DATABASE IF NOT EXISTS dbtest50 DEFAULT CHARACTER SET utf8mb4;
USE dbtest50;

CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	dept VARCHAR(20),
	age INT,
	salary DECIMAL(10,2)
);
INSERT INTO emp(name,dept,age,salary) VALUES
('张三','技术部',25,12000),('李四','技术部',28,15000),('王五','技术部',23,9000),
('赵六','销售部',30,8000),('钱七','销售部',26,11000),('孙八','人事部',24,7000);

-- 1. type=ALL：无索引全表扫描
EXPLAIN SELECT * FROM emp WHERE name = '张三';

-- 2. type=const：主键等值
EXPLAIN SELECT * FROM emp WHERE id = 1;

-- 3. 建索引后 type=ref
CREATE INDEX idx_dept ON emp(dept);
EXPLAIN SELECT * FROM emp WHERE dept = '技术部';

-- 4. type=range：索引范围查询
EXPLAIN SELECT * FROM emp WHERE id BETWEEN 2 AND 5;

-- 5. Using filesort：dept 过滤 + salary 排序，无合适索引
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' ORDER BY salary;

-- 6. 建联合索引消除 filesort：dept 等值 + salary 排序
CREATE INDEX idx_dept_salary ON emp(dept, salary);
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' ORDER BY salary;

-- 7. key_len 观察联合索引用了几列（两个 EXPLAIN 对比）
EXPLAIN SELECT * FROM emp WHERE dept = '技术部';           -- 只用 dept 一列
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND salary = 12000;  -- 用两列

-- 8. 覆盖索引：只查索引列，Extra 出现 Using index
EXPLAIN SELECT dept, salary FROM emp WHERE dept = '技术部';

-- 9. ANALYZE 更新统计信息，帮优化器选索引
ANALYZE TABLE emp;
