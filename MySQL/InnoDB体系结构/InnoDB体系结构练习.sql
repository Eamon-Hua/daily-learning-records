-- InnoDB 体系结构练习：内存/磁盘关键参数、Buffer Pool 统计、表空间与引擎状态
-- dbtest65
CREATE DATABASE IF NOT EXISTS dbtest65 DEFAULT CHARACTER SET utf8mb4;
USE dbtest65;

CREATE TABLE innodb_demo (
	id INT PRIMARY KEY AUTO_INCREMENT,
	title VARCHAR(60) NOT NULL,
	content TEXT,
	INDEX idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO innodb_demo(title,content)
SELECT CONCAT('标题', seq), REPEAT('内容', 20)
FROM (SELECT ROW_NUMBER() OVER () AS seq FROM information_schema.COLUMNS LIMIT 100) t;

-- 1. 内存结构参数
SHOW VARIABLES LIKE 'innodb_buffer_pool_size';
SHOW VARIABLES LIKE 'innodb_buffer_pool_instances';
SHOW VARIABLES LIKE 'innodb_change_buffering';
SHOW VARIABLES LIKE 'innodb_adaptive_hash_index';
SHOW VARIABLES LIKE 'innodb_log_buffer_size';
SHOW VARIABLES LIKE 'innodb_flush_log_at_trx_commit';
SHOW VARIABLES LIKE 'innodb_old_blocks_pct';

-- 2. 磁盘结构参数
SHOW VARIABLES LIKE 'innodb_file_per_table';
SHOW VARIABLES LIKE 'innodb_page_size';
SHOW VARIABLES LIKE 'innodb_doublewrite';
SHOW VARIABLES LIKE 'innodb_undo%';
SHOW VARIABLES LIKE 'innodb_data_file_path';

-- 3. Buffer Pool 运行统计（命中率、脏页、LRU）
SELECT POOL_ID, POOL_SIZE, FREE_BUFFERS, DATABASE_PAGES, MODIFIED_DATABASE_PAGES,
	NUMBER_PAGES_GET, NUMBER_PAGES_READ, HIT_RATE,
	PAGES_NOT_MADE_YOUNG, PAGES_MADE_NOT_YOUNG_RATE
FROM information_schema.INNODB_BUFFER_POOL_STATS;

-- 4. 表空间与文件
SELECT SPACE, NAME, SPACE_TYPE, PAGE_SIZE, ROW_FORMAT, FILE_SIZE, ALLOCATED_SIZE
FROM information_schema.INNODB_TABLESPACES
WHERE NAME LIKE 'dbtest65/%';

SELECT SPACE, PATH
FROM information_schema.INNODB_DATAFILES
WHERE SPACE = (SELECT SPACE FROM information_schema.INNODB_TABLES WHERE NAME='dbtest65/innodb_demo');

-- 5. 表统计与行格式
SELECT TABLE_NAME, ENGINE, TABLE_ROWS, ROW_FORMAT, CREATE_OPTIONS
FROM information_schema.TABLES WHERE TABLE_SCHEMA='dbtest65';

-- 6. 引擎状态摘要（BUFFER POOL、TRANSACTIONS、FILE I/O）
SHOW ENGINE INNODB STATUS\G
