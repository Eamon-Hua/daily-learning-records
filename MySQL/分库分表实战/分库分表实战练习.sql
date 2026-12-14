-- 分库分表实战练习：模拟 2 库 × 4 表分片，取模路由、分片键查询、分布式主键思想
-- db57（用单库内的分表模拟真实分片，实际 Sharding-JDBC 路由到多库多表）
CREATE DATABASE IF NOT EXISTS db57 DEFAULT CHARACTER SET utf8mb4;
USE db57;

-- 1. 建 4 张分表：t_order_0 ~ t_order_3（模拟 order_id % 4 路由）
CREATE TABLE t_order_0 (id BIGINT PRIMARY KEY, user_id INT, order_id INT, amount DECIMAL(10,2), INDEX idx_uid(user_id));
CREATE TABLE t_order_1 (id BIGINT PRIMARY KEY, user_id INT, order_id INT, amount DECIMAL(10,2), INDEX idx_uid(user_id));
CREATE TABLE t_order_2 (id BIGINT PRIMARY KEY, user_id INT, order_id INT, amount DECIMAL(10,2), INDEX idx_uid(user_id));
CREATE TABLE t_order_3 (id BIGINT PRIMARY KEY, user_id INT, order_id INT, amount DECIMAL(10,2), INDEX idx_uid(user_id));

-- 2. 按取模规则插入数据（order_id % 4 决定落哪张表）
-- user_id=10, order_id=25 → 25%4=1 → t_order_1; id 用雪花式大数模拟
INSERT INTO t_order_1 VALUES(1000000000000000001,10,25,199.00);
INSERT INTO t_order_0 VALUES(1000000000000000002,10,24,88.50);
INSERT INTO t_order_2 VALUES(1000000000000000003,11,26,320.00);
INSERT INTO t_order_3 VALUES(1000000000000000004,12,27,56.00);

-- 3. 带分片键查询：order_id=25 直接路由到 t_order_1（单表）
SELECT * FROM t_order_1 WHERE order_id = 25;

-- 4. 不带分片键：需广播到 4 张表再归并（用 UNION ALL 模拟 Sharding-JDBC 的行为）
SELECT * FROM t_order_0 WHERE user_id = 10
UNION ALL SELECT * FROM t_order_1 WHERE user_id = 10
UNION ALL SELECT * FROM t_order_2 WHERE user_id = 10
UNION ALL SELECT * FROM t_order_3 WHERE user_id = 10;

-- 5. 分布式主键：不能用单库自增，雪花 ID 是趋势递增的 BIGINT
-- 观察 id 位数与趋势（BIGINT 范围远大于 INT）
SELECT id, LENGTH(CAST(id AS CHAR)) AS id_len FROM t_order_1;

-- 6. 取模路由验证：order_id % 4 的结果与所在表一致
SELECT order_id, order_id % 4 AS 落表编号 FROM t_order_1;

-- 7. 分片表结构与数据量
SELECT TABLE_NAME, TABLE_ROWS FROM information_schema.TABLES
WHERE TABLE_SCHEMA='db57' AND TABLE_NAME LIKE 't_order%';
