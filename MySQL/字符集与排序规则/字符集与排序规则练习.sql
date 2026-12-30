-- 字符集与排序规则练习：大小写/重音比较、COLLATE 指定与列级配置核对
-- dbtest80
CREATE DATABASE IF NOT EXISTS dbtest80 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE dbtest80;

CREATE TABLE coll_ai_ci (
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(50) NOT NULL,
	KEY idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE coll_bin (
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(50) NOT NULL,
	KEY idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin;

INSERT INTO coll_ai_ci(name) VALUES ('abc'),('ABC'),('cafe'),('café'),('中文😀');
INSERT INTO coll_bin(name) VALUES ('abc'),('ABC'),('cafe'),('café'),('中文😀');

-- 1. 大小写不敏感与二进制敏感的判等差异
SELECT 'ai_ci 下 abc=ABC' AS test, ('abc' COLLATE utf8mb4_0900_ai_ci) = ('ABC' COLLATE utf8mb4_0900_ai_ci) AS equal_result;
SELECT 'bin 下 abc=ABC' AS test, ('abc' COLLATE utf8mb4_bin) = ('ABC' COLLATE utf8mb4_bin) AS equal_result;
SELECT 'ai_ci 下 cafe=café' AS test, ('cafe' COLLATE utf8mb4_0900_ai_ci) = ('café' COLLATE utf8mb4_0900_ai_ci) AS equal_result;

-- 2. GROUP BY 受排序规则影响：ai_ci 合并大小写，bin 区分
SELECT name, COUNT(*) AS cnt FROM coll_ai_ci GROUP BY name ORDER BY name;
SELECT name, COUNT(*) AS cnt FROM coll_bin GROUP BY name ORDER BY name;

-- 3. 显式 COLLATE 临时改变比较规则
SELECT id, name FROM coll_ai_ci WHERE name COLLATE utf8mb4_bin = 'ABC';

-- 4. 排序规则冲突与显式统一（两表列规则不同，比较时需 COLLATE）
SELECT a.name AS ai_name, b.name AS bin_name
FROM coll_ai_ci a JOIN coll_bin b
  ON a.name COLLATE utf8mb4_bin = b.name COLLATE utf8mb4_bin;

-- 5. 核对库、表、列三级字符集与排序规则
SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME
FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = 'dbtest80';
SELECT TABLE_NAME, TABLE_COLLATION FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'dbtest80';
SELECT TABLE_NAME, COLUMN_NAME, CHARACTER_SET_NAME, COLLATION_NAME
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = 'dbtest80' AND DATA_TYPE IN ('varchar','char');

-- 6. 查看 utf8mb4 可用排序规则
SHOW COLLATION WHERE Charset = 'utf8mb4' AND Collation LIKE 'utf8mb4_0900%';
