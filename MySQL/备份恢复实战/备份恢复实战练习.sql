-- 备份恢复实战练习：binlog 状态查看、备份相关变量、逻辑备份的导出导入验证
-- dbtest48
CREATE DATABASE IF NOT EXISTS dbtest48 DEFAULT CHARACTER SET utf8mb4;
USE dbtest48;

CREATE TABLE account(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	balance DECIMAL(10,2)
);
INSERT INTO account(name,balance) VALUES('甲',1000),('乙',2000),('丙',3000);

-- 1. binlog 开关与文件（时间点恢复的前提）
SHOW VARIABLES LIKE 'log_bin';
SHOW VARIABLES LIKE 'binlog_format';
SHOW VARIABLES LIKE 'binlog_expire_logs_seconds';
SHOW BINARY LOGS;

-- 2. 当前正在写的 binlog 与位置（备份时记录此位置用于对齐）
SHOW MASTER STATUS;

-- 3. 产生变更，再看事件（ROW 格式下 DML 事件可查）
UPDATE account SET balance = balance - 500 WHERE id = 1;
UPDATE account SET balance = balance + 500 WHERE id = 2;
SHOW BINLOG EVENTS;

-- 4. 查看当前数据（模拟"备份后"的状态）
SELECT * FROM account ORDER BY id;

-- 5. 全量逻辑备份与恢复（命令行执行，此处以注释记录）
-- 备份：mysqldump -u root -p --databases dbtest48 --single-transaction --routines > dbtest48.sql
-- 注意：--single-transaction 对 InnoDB 一致性读不锁表；--routines 导出存储过程
-- 恢复：mysql -u root -p < dbtest48.sql
-- 时间点恢复：mysqlbinlog --stop-datetime="误操作前一刻" binlog.000xxx | mysql -u root -p

-- 6. 只导表结构（--no-data / -d）
-- mysqldump -u root -p -d dbtest48 account > account_schema.sql
