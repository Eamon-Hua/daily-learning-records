-- 数据库架构面试综合练习：容量估算、表结构与索引核对、长事务与慢查询归因
-- dbtest87
CREATE DATABASE IF NOT EXISTS dbtest87 DEFAULT CHARACTER SET utf8mb4;
USE dbtest87;

CREATE TABLE arch_user (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	user_no VARCHAR(32) NOT NULL,
	name VARCHAR(40) NOT NULL,
	dept VARCHAR(30) NOT NULL,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	UNIQUE KEY uk_user_no (user_no),
	KEY idx_dept (dept)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE arch_order (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	user_id BIGINT UNSIGNED NOT NULL,
	order_no VARCHAR(40) NOT NULL,
	amount DECIMAL(12,2) NOT NULL,
	status TINYINT NOT NULL DEFAULT 0,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	UNIQUE KEY uk_order_no (order_no),
	KEY idx_user_status_time (user_id, status, create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表，按 user_id 分片';

INSERT INTO arch_user(user_no,name,dept) VALUES ('U001','张三','技术部'),('U002','李四','销售部');
INSERT INTO arch_order(user_id,order_no,amount,status) VALUES (1,'O001',120.00,1),(2,'O002',350.00,0),(1,'O003',80.00,1);

-- 1. 容量估算所需元数据：行数、平均行长度、数据与索引字节数
SELECT TABLE_NAME, ENGINE, TABLE_ROWS, AVG_ROW_LENGTH, DATA_LENGTH, INDEX_LENGTH,
	ROUND((DATA_LENGTH + INDEX_LENGTH) / 1024 / 1024, 2) AS total_mb
FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'dbtest87' ORDER BY TABLE_NAME;

-- 2. 分片键核对：订单高频查询是否命中以 user_id 开头的联合索引
EXPLAIN SELECT id, order_no, amount FROM arch_order
WHERE user_id = 1 AND status = 1 ORDER BY create_time DESC LIMIT 20;
SELECT id, order_no, amount FROM arch_order
WHERE user_id = 1 AND status = 1 ORDER BY create_time DESC LIMIT 20;

-- 3. 冗余索引与缺失主键核对
SELECT TABLE_NAME, INDEX_NAME, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS cols
FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = 'dbtest87'
GROUP BY TABLE_NAME, INDEX_NAME ORDER BY TABLE_NAME, INDEX_NAME;

-- 4. 活跃事务与锁等待（线上止损时定位长事务与阻塞者）
SELECT trx_id, trx_state, TIMESTAMPDIFF(SECOND, trx_started, NOW()) AS active_sec,
	trx_mysql_thread_id FROM information_schema.INNODB_TRX ORDER BY trx_started;
SELECT REQUESTING_ENGINE_TRANSACTION_ID, BLOCKING_ENGINE_TRANSACTION_ID
FROM performance_schema.data_lock_waits;

-- 5. 主从复制状态查看模板（本实例为主库，返回空集）
SELECT CHANNEL_NAME, SOURCE_UUID, SERVICE_STATE
FROM performance_schema.replication_connection_status;
