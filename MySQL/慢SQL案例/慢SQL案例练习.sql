-- 慢 SQL 案例练习：复现索引失效并用 EXPLAIN 对比优化前后
-- db58
CREATE DATABASE IF NOT EXISTS db58 DEFAULT CHARACTER SET utf8mb4;
USE db58;

CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	age INT,
	dept VARCHAR(20),
	phone VARCHAR(15),
	create_time DATETIME,
	INDEX idx_dept_age(dept, age),
	INDEX idx_phone(phone),
	INDEX idx_create(create_time)
);
INSERT INTO emp(name,age,dept,phone,create_time) VALUES
('张三',25,'技术部','13800138000','2026-03-10'),
('李四',28,'技术部','13900139000','2026-06-20'),
('王五',23,'销售部','13700137000','2026-01-05'),
('赵六',30,'销售部','13600136000','2026-09-15');

-- 1. 违反最左前缀：跳过 dept 直接用 age → 失效
EXPLAIN SELECT * FROM emp WHERE age = 25;
-- 对照：带 dept → 用 idx_dept_age
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND age = 25;

-- 2. 列上套函数 → 失效
EXPLAIN SELECT * FROM emp WHERE YEAR(create_time) = 2026;
-- 优化：改成范围 → 用 idx_create
EXPLAIN SELECT * FROM emp WHERE create_time >= '2026-01-01' AND create_time < '2027-01-01';

-- 3. 隐式转换：varchar 列传数字 → 失效
EXPLAIN SELECT * FROM emp WHERE phone = 13800138000;
-- 优化：传字符串 → 用 idx_phone
EXPLAIN SELECT * FROM emp WHERE phone = '13800138000';

-- 4. LIKE 前缀通配 → 失效
EXPLAIN SELECT * FROM emp WHERE name LIKE '%三';

-- 5. OR 连接未索引列 → 失效（name 无索引）
EXPLAIN SELECT * FROM emp WHERE phone = '13800138000' OR name = '张三';

-- 6. 联合索引范围列后的列用不上
EXPLAIN SELECT * FROM emp WHERE dept > '技术部' AND age = 25;
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND age > 25;

-- 7. 综合案例：建覆盖过滤+排序的联合索引，消除 filesort
CREATE INDEX idx_dept_time_age ON emp(dept, create_time, age);
EXPLAIN SELECT * FROM emp
WHERE dept='技术部' AND create_time >= '2026-01-01' AND create_time < '2027-01-01'
ORDER BY age;
