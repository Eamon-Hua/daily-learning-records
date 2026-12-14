-- 高可用练习：主从复制状态、复制相关参数、GTID（单机上查看变量与状态）
-- db56
CREATE DATABASE IF NOT EXISTS db56 DEFAULT CHARACTER SET utf8mb4;
USE db56;

-- 1. 节点标识与复制基础参数
SHOW VARIABLES LIKE 'server_id';
SHOW VARIABLES LIKE 'server_uuid';
SHOW VARIABLES LIKE 'log_bin';
SHOW VARIABLES LIKE 'binlog_format';

-- 2. 从库复制状态（单机无主从时为空/未启动，字段结构可看）
SHOW REPLICA STATUS;
-- 关键字段: Replica_IO_Running / Replica_SQL_Running / Seconds_Behind_Source / Last_Error

-- 3. 并行复制与 relay log 参数
SHOW VARIABLES LIKE 'replica_parallel_workers';
SHOW VARIABLES LIKE 'relay_log%';
SHOW VARIABLES LIKE 'sync_relay_log';

-- 4. GTID（全局事务 ID，主从切换与故障恢复用）
SHOW VARIABLES LIKE 'gtid_mode';
SHOW VARIABLES LIKE 'enforce_gtid_consistency';
SHOW MASTER STATUS;

-- 5. 半同步复制插件状态（若安装了 semisync 才有值）
SHOW VARIABLES LIKE 'rpl_semi_sync%';

-- 6. 复制线程（SHOW PROCESSLIST 看 binlog dump / replica I/O / replica SQL）
SHOW PROCESSLIST;

-- 7. 主从切换相关：自增 ID 冲突避免（双主场景）
SHOW VARIABLES LIKE 'auto_increment_increment';
SHOW VARIABLES LIKE 'auto_increment_offset';

-- 模拟一张带自增主键的表（双主时两节点用不同 offset 避免冲突）
CREATE TABLE order_seq(
	id INT PRIMARY KEY AUTO_INCREMENT,
	remark VARCHAR(30)
);
INSERT INTO order_seq(remark) VALUES('node1'),('node2');
SELECT * FROM order_seq;
