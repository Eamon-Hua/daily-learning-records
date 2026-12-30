-- MySQL8 新特性进阶练习：Instant 加列、函数索引、降序索引、直方图与 SKIP LOCKED
-- dbtest86
CREATE DATABASE IF NOT EXISTS dbtest86 DEFAULT CHARACTER SET utf8mb4;
USE dbtest86;

CREATE TABLE m8_user (
	id INT PRIMARY KEY AUTO_INCREMENT,
	email VARCHAR(80) NOT NULL,
	dept VARCHAR(30) NOT NULL,
	age INT NOT NULL,
	score INT NOT NULL,
	KEY idx_dept_age (dept ASC, age DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO m8_user(email,dept,age,score) VALUES
('Alice@Example.com','技术',28,90),('BOB@example.com','技术',35,80),
('carol@example.com','销售',25,95),('Dave@Example.COM','销售',40,70);

-- 1. Instant 末尾加列：只改元数据，不拷贝表
ALTER TABLE m8_user ALGORITHM=INSTANT, ADD COLUMN remark VARCHAR(50) NULL DEFAULT NULL;

-- 2. 函数索引：支持 LOWER(email) 等值查询
CREATE INDEX idx_lower_email ON m8_user ((LOWER(email)));
EXPLAIN SELECT id, email FROM m8_user WHERE LOWER(email) = 'alice@example.com';
SELECT id, email FROM m8_user WHERE LOWER(email) = 'alice@example.com';

-- 3. 降序索引：混合排序方向避免 filesort
EXPLAIN SELECT dept, age FROM m8_user ORDER BY dept ASC, age DESC;
SELECT dept, age FROM m8_user ORDER BY dept ASC, age DESC;

-- 4. 直方图：为倾斜列收集分布并查看元数据
ANALYZE TABLE m8_user UPDATE HISTOGRAM ON score WITH 4 BUCKETS;
SELECT COLUMN_NAME, JSON_EXTRACT(HISTOGRAM, '$.buckets') AS buckets_preview
FROM information_schema.COLUMN_STATISTICS
WHERE SCHEMA_NAME = 'dbtest86' AND TABLE_NAME = 'm8_user';
ANALYZE TABLE m8_user DROP HISTOGRAM ON score;

-- 5. SET PERSIST 用法与 SET_VAR 单语句 hint 示例（此处用 SET SESSION 避免改动实例全局配置）
SET SESSION sort_buffer_size = 262144;
SELECT /*+ SET_VAR(sort_buffer_size=524288) */ id, email FROM m8_user ORDER BY score DESC;
-- SET PERSIST max_connections = 500;  -- 持久化到 mysqld-auto.cnf，重启生效

-- 6. SKIP LOCKED / NOWAIT 应用示例（单会话无冲突时正常返回）
START TRANSACTION;
SELECT id, email FROM m8_user ORDER BY id LIMIT 2 FOR UPDATE SKIP LOCKED;
COMMIT;
SELECT @@GLOBAL.innodb_dedicated_server AS dedicated_server;
