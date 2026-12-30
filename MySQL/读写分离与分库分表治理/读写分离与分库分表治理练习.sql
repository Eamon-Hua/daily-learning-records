-- 读写分离与分库分表治理练习：按 user_id 取模分表、单分片查询与跨片归并
-- dbtest78
CREATE DATABASE IF NOT EXISTS dbtest78 DEFAULT CHARACTER SET utf8mb4;
USE dbtest78;

CREATE TABLE shard_order_0 (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, amount DECIMAL(10,2) NOT NULL, create_time DATETIME NOT NULL, KEY idx_user_time (user_id, create_time)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE shard_order_1 (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, amount DECIMAL(10,2) NOT NULL, create_time DATETIME NOT NULL, KEY idx_user_time (user_id, create_time)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE shard_order_2 (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, amount DECIMAL(10,2) NOT NULL, create_time DATETIME NOT NULL, KEY idx_user_time (user_id, create_time)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE shard_order_3 (id BIGINT PRIMARY KEY, user_id BIGINT NOT NULL, amount DECIMAL(10,2) NOT NULL, create_time DATETIME NOT NULL, KEY idx_user_time (user_id, create_time)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 路由规则：shard_no = user_id % 4
INSERT INTO shard_order_0(id,user_id,amount,create_time) VALUES (1001, 100, 25.00, '2026-01-10 10:00:00'), (1005, 104, 60.00, '2026-01-12 10:00:00');
INSERT INTO shard_order_1(id,user_id,amount,create_time) VALUES (1002, 101, 35.00, '2026-01-11 10:00:00');
INSERT INTO shard_order_2(id,user_id,amount,create_time) VALUES (1003, 102, 45.00, '2026-01-11 11:00:00');
INSERT INTO shard_order_3(id,user_id,amount,create_time) VALUES (1004, 103, 55.00, '2026-01-12 09:00:00');

-- 1. 带分片键的单分片点查：只扫描一张表
EXPLAIN SELECT * FROM shard_order_2 WHERE user_id = 102 ORDER BY create_time DESC LIMIT 10;
SELECT * FROM shard_order_2 WHERE user_id = 102;

-- 2. 不带分片键的全局汇总：广播到 4 张表后在应用层/中间件归并
SELECT COUNT(*) AS total_orders, SUM(amount) AS total_amount FROM (
	SELECT amount FROM shard_order_0 UNION ALL
	SELECT amount FROM shard_order_1 UNION ALL
	SELECT amount FROM shard_order_2 UNION ALL
	SELECT amount FROM shard_order_3
) all_shards;

-- 3. 跨片 TopN 归并：各分片先取 Top3，再全局排序取 Top3
SELECT id, user_id, amount FROM (
	SELECT * FROM (SELECT id, user_id, amount FROM shard_order_0 ORDER BY amount DESC LIMIT 3) a
	UNION ALL SELECT * FROM (SELECT id, user_id, amount FROM shard_order_1 ORDER BY amount DESC LIMIT 3) b
	UNION ALL SELECT * FROM (SELECT id, user_id, amount FROM shard_order_2 ORDER BY amount DESC LIMIT 3) c
	UNION ALL SELECT * FROM (SELECT id, user_id, amount FROM shard_order_3 ORDER BY amount DESC LIMIT 3) d
) g ORDER BY amount DESC LIMIT 3;

-- 4. 全局表冗余：字典表在每个分片存在同名副本，避免跨片 JOIN
CREATE TABLE shard_dict (code VARCHAR(20) PRIMARY KEY, label VARCHAR(50) NOT NULL) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO shard_dict(code,label) VALUES ('PAID','已支付'),('UNPAID','待支付');
SELECT o.id, o.amount, d.label FROM shard_order_2 o JOIN shard_dict d ON d.code = 'PAID' WHERE o.user_id = 102;
