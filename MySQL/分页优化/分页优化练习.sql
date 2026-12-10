-- 分页优化练习：深分页 limit offset、游标分页、延迟关联
-- dbtest54
CREATE DATABASE IF NOT EXISTS dbtest54 DEFAULT CHARACTER SET utf8mb4;
USE dbtest54;

CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	dept VARCHAR(20),
	salary DECIMAL(10,2),
	create_time DATETIME,
	INDEX idx_create_time(create_time)
);

-- 造数据（用递归 CTE 生成 1000 行）
INSERT INTO emp(name,dept,salary,create_time)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n < 1000)
SELECT CONCAT('员工',n), CONCAT('部门',n%5), 5000+n*10, DATE_ADD('2026-01-01', INTERVAL n DAY)
FROM seq;

-- 1. 普通分页：前 10 条
EXPLAIN SELECT * FROM emp ORDER BY id LIMIT 0, 10;
SELECT * FROM emp ORDER BY id LIMIT 0, 10;

-- 2. 深分页：offset 大，需扫描丢弃前面行（看 rows）
EXPLAIN SELECT * FROM emp ORDER BY id LIMIT 900, 10;
SELECT id, name FROM emp ORDER BY id LIMIT 900, 10;

-- 3. 游标分页：以上一页最大 id 为起点，走主键范围，只扫 10 行
EXPLAIN SELECT * FROM emp WHERE id > 890 ORDER BY id LIMIT 10;
SELECT id, name FROM emp WHERE id > 890 ORDER BY id LIMIT 10;

-- 4. 延迟关联：先按 create_time 索引取 10 个 id，再回表
EXPLAIN SELECT e.* FROM emp e
JOIN (SELECT id FROM emp ORDER BY create_time LIMIT 900, 10) t ON e.id = t.id;
SELECT e.id, e.name FROM emp e
JOIN (SELECT id FROM emp ORDER BY create_time LIMIT 900, 10) t ON e.id = t.id;

-- 5. 子查询单独看：覆盖索引，Extra 出现 Using index
EXPLAIN SELECT id FROM emp ORDER BY create_time LIMIT 900, 10;
