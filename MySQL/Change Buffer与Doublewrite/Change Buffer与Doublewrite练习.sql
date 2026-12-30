-- Change Buffer 与 Doublewrite 练习：查看缓冲配置、状态变量与二级索引写入观测
-- dbtest73
CREATE DATABASE IF NOT EXISTS dbtest73 DEFAULT CHARACTER SET utf8mb4;
USE dbtest73;

CREATE TABLE write_log (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	biz_no VARCHAR(40) NOT NULL,
	status TINYINT NOT NULL DEFAULT 0,
	amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	KEY idx_status (status),
	KEY idx_biz_no (biz_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 查看 Change Buffer 与 Doublewrite 相关配置
SHOW VARIABLES LIKE 'innodb_change_buffering';
SHOW VARIABLES LIKE 'innodb_change_buffer_max_size';
SHOW VARIABLES LIKE 'innodb_doublewrite%';
SHOW VARIABLES LIKE 'innodb_buffer_pool_size';

-- 2. 记录变更前的状态变量基线
SHOW GLOBAL STATUS LIKE 'Innodb_ibuf%';
SHOW GLOBAL STATUS LIKE 'Innodb_dblwr%';

-- 3. 批量写入并更新非唯一二级索引列，触发 Change Buffer 记录
DELIMITER //
CREATE PROCEDURE p_batch_write(IN n INT)
BEGIN
	DECLARE i INT DEFAULT 1;
	WHILE i <= n DO
		INSERT INTO write_log(biz_no, status, amount) VALUES (CONCAT('BIZ-', LPAD(i, 6, '0')), 0, i * 1.25);
		SET i = i + 1;
	END WHILE;
	UPDATE write_log SET status = status + 1 WHERE id <= n;
END//
DELIMITER ;

CALL p_batch_write(500);
DROP PROCEDURE p_batch_write;

-- 4. 查看写入后的状态变量与索引统计
SHOW GLOBAL STATUS LIKE 'Innodb_ibuf%';
SHOW GLOBAL STATUS LIKE 'Innodb_dblwr%';
SELECT INDEX_NAME, CARDINALITY FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'dbtest73' AND TABLE_NAME = 'write_log';

-- 5. 读取索引列触发可能存在的页读取与 change buffer 合并
SELECT status, COUNT(*) FROM write_log GROUP BY status;
SELECT INDEX_NAME, COLUMN_NAME FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'dbtest73' AND TABLE_NAME = 'write_log' ORDER BY INDEX_NAME, SEQ_IN_INDEX;
