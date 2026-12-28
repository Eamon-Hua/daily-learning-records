-- 备份恢复策略练习：binlog 配置检查、位点定位与基于快照表的时间点恢复演练
-- dbtest66
CREATE DATABASE IF NOT EXISTS dbtest66 DEFAULT CHARACTER SET utf8mb4;
USE dbtest66;

CREATE TABLE biz_order (
	id INT PRIMARY KEY AUTO_INCREMENT,
	order_no VARCHAR(32) NOT NULL,
	amount DECIMAL(10,2) NOT NULL,
	status TINYINT NOT NULL DEFAULT 1,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO biz_order(order_no,amount) VALUES ('ORD-001',100.00),('ORD-002',200.00);

-- 1. 检查 binlog 与备份相关配置
SHOW VARIABLES LIKE 'log_bin';
SHOW VARIABLES LIKE 'binlog_format';
SHOW VARIABLES LIKE 'binlog_row_image';
SHOW BINARY LOGS;
SELECT @@GLOBAL.gtid_mode;

-- 2. 时间点恢复演练（模拟：全量快照表 + 快照后的增量操作 + 误操作）
-- 全量备份时间点的数据快照
CREATE TABLE biz_order_full_backup AS SELECT * FROM biz_order;

-- 快照之后的新增（相当于 binlog 增量）
INSERT INTO biz_order(order_no,amount) VALUES ('ORD-003',300.00);

-- 误操作：把状态全部置为 0
UPDATE biz_order SET status = 0;
SELECT * FROM biz_order ORDER BY id;

-- 3. 恢复演练：用全量备份 + 增量重放（按 order_no 幂等插入），恢复到误操作前状态
INSERT INTO biz_order_full_backup(order_no, amount, status, create_time)
SELECT order_no, amount, 1, create_time FROM biz_order
WHERE order_no NOT IN (SELECT order_no FROM biz_order_full_backup);

SELECT '恢复后' AS stage, b.* FROM biz_order_full_backup b ORDER BY b.id;
SELECT COUNT(*) AS total_orders, SUM(amount) AS total_amount FROM biz_order_full_backup;

-- 4. 生成备份命令与 PITR 回放命令（在操作系统执行，此处注释保留）
-- mysqldump -u root -p --single-transaction --source-data=2 --flush-logs --databases dbtest66 > full.sql
-- mysqlbinlog --stop-datetime="2026-12-17 10:29:59" binlog.000001 | mysql -u root -p

-- 5. 查看 binlog 事件（默认当前文件）
SHOW BINLOG EVENTS LIMIT 20;
