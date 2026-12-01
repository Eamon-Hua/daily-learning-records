-- 慢查询日志练习：开启、设阈值、触发记录、查看状态
-- dbtest36
USE dbtest36;

-- 1. 查看慢查询日志状态
SHOW VARIABLES LIKE 'slow_query_log%';
SHOW VARIABLES LIKE 'long_query_time';

-- 2. 开启慢日志并设阈值 1 秒（临时实例内 SET GLOBAL 即可验证）
SET GLOBAL slow_query_log = ON;
SET GLOBAL long_query_time = 1;
SHOW GLOBAL VARIABLES LIKE 'long_query_time';
SHOW GLOBAL VARIABLES LIKE 'slow_query_log%';

-- 3. 建数据准备
CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	ename VARCHAR(15) NOT NULL,
	salary DOUBLE(10,2)
);
INSERT INTO emp(ename, salary)
WITH RECURSIVE seq(n) AS (
	SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 1000
)
SELECT CONCAT('员工', n), 3000 + n FROM seq;

-- 4. 触发一条慢 SQL：SLEEP(1.5) 超过阈值 1 秒，会被记录
SELECT SLEEP(1.5);

-- 5. 扫描行数与返回行数的比值分析思路
SELECT COUNT(*) FROM emp;                          -- Rows_examined ≈ 1000, Rows_sent = 1
SELECT * FROM emp WHERE id = 500;                  -- 主键查询，1 行

-- 6. 未走索引记录开关
SET GLOBAL log_queries_not_using_indexes = OFF;
SHOW VARIABLES LIKE 'log_queries_not_using_indexes';

-- 7. 性能分析相关：profiling 可看单条 SQL 的耗时构成（8.0 已弃用，SHOW PROFILE 备用）
SET profiling = 1;
SELECT COUNT(*) FROM emp WHERE salary > 1000;
SHOW PROFILES;
SET profiling = 0;
