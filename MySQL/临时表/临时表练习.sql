-- 临时表练习：创建、会话隔离、遮蔽同名表、事务行为、显式删除
-- dbtest45
USE dbtest45;

-- 1. 准备正式表
CREATE TABLE emp(id INT PRIMARY KEY, name VARCHAR(20), salary DOUBLE(10,2));
INSERT INTO emp VALUES(1, '张三', 5000), (2, '李四', 8000), (3, '王五', 12000);

-- 2. 创建临时表并填充中间结果
CREATE TEMPORARY TABLE tmp_summary(
	dept VARCHAR(10),
	total DOUBLE(10,2)
);
INSERT INTO tmp_summary
SELECT dept, SUM(salary) FROM (
	SELECT CASE WHEN id % 2 = 0 THEN 'A组' ELSE 'B组' END AS dept, salary FROM emp
) t GROUP BY dept;
SELECT * FROM tmp_summary;

-- 3. SHOW TABLES 不显示临时表
SHOW TABLES;

-- 4. 遮蔽同名表：临时表与正式表同名，当前会话访问的是临时表
CREATE TEMPORARY TABLE emp(id INT, note VARCHAR(20));
INSERT INTO emp VALUES(100, '临时表数据');
SELECT * FROM emp;   -- 看到的是临时表
DROP TEMPORARY TABLE emp;
SELECT * FROM emp;   -- 恢复看到正式表

-- 5. 事务行为：InnoDB 临时表的 DML 可回滚
START TRANSACTION;
UPDATE emp SET salary = salary + 100 WHERE id = 1;
SELECT * FROM emp WHERE id = 1;   -- 5100
ROLLBACK;
SELECT * FROM emp WHERE id = 1;   -- 恢复 5000

-- 6. 不同会话可以建同名临时表（新连接里执行，互不干扰）：
-- CREATE TEMPORARY TABLE tmp_summary(id INT);
-- 断开连接后该临时表自动删除

-- 7. 显式删除
DROP TEMPORARY TABLE IF EXISTS tmp_summary;
