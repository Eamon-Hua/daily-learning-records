-- GTID 主从复制与延迟治理练习：GTID 参数与执行集合、复制状态视图、空事务跳过模板
-- dbtest76
CREATE DATABASE IF NOT EXISTS dbtest76 DEFAULT CHARACTER SET utf8mb4;
USE dbtest76;

CREATE TABLE gtid_order (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	order_no VARCHAR(40) NOT NULL,
	amount DECIMAL(10,2) NOT NULL,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	UNIQUE KEY uk_order_no (order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO gtid_order(order_no, amount) VALUES ('G001', 50.00), ('G002', 80.00);

-- 1. 查看 GTID 与复制相关参数
SHOW VARIABLES LIKE 'gtid_mode';
SHOW VARIABLES LIKE 'enforce_gtid_consistency';
SHOW VARIABLES LIKE 'server_uuid';
SHOW VARIABLES LIKE 'replica_parallel%';
SHOW VARIABLES LIKE 'replica_preserve_commit_order';
SHOW VARIABLES LIKE 'binlog_format';

-- 2. 查看当前实例已执行的 GTID 集合与 GTID 执行表
SELECT @@GLOBAL.gtid_executed AS executed_gtids;
SELECT source_uuid, interval_start, interval_end FROM mysql.gtid_executed ORDER BY source_uuid, interval_start;

-- 3. 查看复制通道与 applier 状态（单机实例返回空集）
SELECT CHANNEL_NAME, SOURCE_UUID, THREAD_ID, SERVICE_STATE
FROM performance_schema.replication_connection_status;
SELECT CHANNEL_NAME, THREAD_ID, SERVICE_STATE
FROM performance_schema.replication_applier_status_by_worker;

-- 4. 查看本实例产生的 GTID 事务
SHOW BINLOG EVENTS LIMIT 20;

-- 5. GTID 模式下注入空事务跳过某条错误事务的模板（按顺序执行，替换为自己环境的 UUID:TID）
-- SET SESSION GTID_NEXT = '00000000-0000-0000-0000-000000000000:1';
-- BEGIN; COMMIT;
-- SET SESSION GTID_NEXT = AUTOMATIC;
SELECT @@SESSION.gtid_next AS gtid_next;
