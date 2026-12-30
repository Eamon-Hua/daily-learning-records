-- Buffer Pool 调优与命中率练习：查看缓冲池参数、实例统计与扫描影响
-- dbtest74
CREATE DATABASE IF NOT EXISTS dbtest74 DEFAULT CHARACTER SET utf8mb4;
USE dbtest74;

CREATE TABLE bp_orders (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	order_no VARCHAR(40) NOT NULL,
	user_id BIGINT UNSIGNED NOT NULL,
	amount DECIMAL(10,2) NOT NULL,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO bp_orders(order_no,user_id,amount)
SELECT CONCAT('NO-', LPAD(n, 6, '0')), n % 500, ROUND(n * 1.37, 2)
FROM (SELECT ROW_NUMBER() OVER () AS n FROM information_schema.COLUMNS LIMIT 1000) s;

-- 1. 查看缓冲池核心参数
SHOW VARIABLES LIKE 'innodb_buffer_pool%';
SHOW VARIABLES LIKE 'innodb_old_blocks%';

-- 2. 按实例统计命中率、磁盘读与脏页
SELECT POOL_ID, NUMBER_PAGES_GET, NUMBER_PAGES_READ, HIT_RATE,
	MODIFIED_DATABASE_PAGES, PAGES_MADE_NOT_YOUNG_RATE
FROM information_schema.INNODB_BUFFER_POOL_STATS ORDER BY POOL_ID;

-- 3. 汇总命中率（HIT_RATE 为千分比，除以 10 得百分比）
SELECT SUM(NUMBER_PAGES_GET) AS logical_reads,
	SUM(NUMBER_PAGES_READ) AS physical_reads,
	ROUND(SUM(HIT_RATE) / 10 / COUNT(*), 3) AS avg_hit_rate_pct
FROM information_schema.INNODB_BUFFER_POOL_STATS;

-- 4. 反复执行热点查询，观察逻辑读增长而磁盘读基本稳定
SELECT id, order_no, amount FROM bp_orders WHERE user_id = 42 ORDER BY id LIMIT 20;
SELECT id, order_no, amount FROM bp_orders WHERE user_id = 42 ORDER BY id LIMIT 20;
SELECT POOL_ID, NUMBER_PAGES_GET, NUMBER_PAGES_READ, HIT_RATE
FROM information_schema.INNODB_BUFFER_POOL_STATS ORDER BY POOL_ID;

-- 5. 查看 BUFFER POOL AND MEMORY 段摘要（整段输出）
SHOW ENGINE INNODB STATUS\G
