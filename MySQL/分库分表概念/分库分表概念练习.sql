-- 分库分表概念练习：取模分片模拟、分区表、全局 ID、跨分片查询思路
-- dbtest43
USE dbtest43;

-- 1. 分片路由模拟：user_id 取模决定分片
CREATE TABLE sharding_demo(
	user_id INT,
	shard INT GENERATED ALWAYS AS (user_id % 4) STORED,
	order_no VARCHAR(30)
);
INSERT INTO sharding_demo(user_id, order_no)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n < 20)
SELECT n, CONCAT('OD', LPAD(n, 6, '0')) FROM seq;

-- 查询某个分片的数据（模拟按分片键路由）
SELECT user_id, shard, order_no FROM sharding_demo WHERE shard = 0;
SELECT shard, COUNT(*) AS 数据量 FROM sharding_demo GROUP BY shard;

-- 2. MySQL 分区表：按范围分区（单实例内，对外仍是一张大表）
CREATE TABLE orders_partition(
	id INT,
	order_date DATE,
	amount DOUBLE(10,2),
	PRIMARY KEY(id, order_date)
) PARTITION BY RANGE (YEAR(order_date)) (
	PARTITION p2024 VALUES LESS THAN (2025),
	PARTITION p2025 VALUES LESS THAN (2026),
	PARTITION p2026 VALUES LESS THAN (2027),
	PARTITION pmax VALUES LESS THAN MAXVALUE
);
INSERT INTO orders_partition VALUES
(1, '2024-06-01', 100), (2, '2025-03-15', 200), (3, '2026-11-01', 300);
SELECT PARTITION_NAME, TABLE_ROWS FROM information_schema.PARTITIONS
WHERE TABLE_NAME = 'orders_partition' AND TABLE_SCHEMA = 'dbtest43';
EXPLAIN SELECT * FROM orders_partition WHERE order_date = '2025-03-15';

-- 3. 全局唯一 ID 模拟：号段表（多库分表不能依赖 AUTO_INCREMENT）
CREATE TABLE id_sequence(
	biz_tag VARCHAR(20) PRIMARY KEY,
	next_id BIGINT NOT NULL
);
INSERT INTO id_sequence VALUES('order', 1000);
-- 原子取号：先读再更新，或在应用层用 Redis INCR / Snowflake
SELECT next_id FROM id_sequence WHERE biz_tag = 'order' FOR UPDATE;
UPDATE id_sequence SET next_id = next_id + 100 WHERE biz_tag = 'order';
SELECT next_id FROM id_sequence WHERE biz_tag = 'order';

-- 4. 水平分表后跨分片统计：在各分片查询后应用层归并
CREATE TABLE orders_0(id INT, user_id INT, amount DOUBLE(10,2));
CREATE TABLE orders_1(id INT, user_id INT, amount DOUBLE(10,2));
INSERT INTO orders_0 VALUES(1, 2, 50), (2, 4, 70);
INSERT INTO orders_1 VALUES(3, 1, 60), (4, 3, 80);
SELECT 'orders_0' AS 分片, SUM(amount) AS 总额 FROM orders_0
UNION ALL
SELECT 'orders_1', SUM(amount) FROM orders_1;
