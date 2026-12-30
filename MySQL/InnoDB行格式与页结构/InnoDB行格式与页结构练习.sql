-- InnoDB 行格式与页结构练习：建不同行格式表、长字段溢出观测与元数据查询
-- dbtest72
CREATE DATABASE IF NOT EXISTS dbtest72 DEFAULT CHARACTER SET utf8mb4;
USE dbtest72;

CREATE TABLE row_dynamic (
	id INT PRIMARY KEY AUTO_INCREMENT,
	title VARCHAR(100) NOT NULL,
	content TEXT,
	KEY idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

CREATE TABLE row_compact (
	id INT PRIMARY KEY AUTO_INCREMENT,
	title VARCHAR(100) NOT NULL,
	content TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=COMPACT;

INSERT INTO row_dynamic(title, content) VALUES ('短内容', REPEAT('A', 100));
INSERT INTO row_dynamic(title, content) VALUES ('长内容', REPEAT('B', 16000));
INSERT INTO row_compact(title, content) VALUES ('短内容', REPEAT('C', 100));
INSERT INTO row_compact(title, content) VALUES ('长内容', REPEAT('D', 16000));

-- 1. 通过 SHOW TABLE STATUS 查看行格式、平均行长度与数据长度
SHOW TABLE STATUS LIKE 'row_dynamic';
SHOW TABLE STATUS LIKE 'row_compact';

-- 2. 通过 INNODB_TABLES 查看行格式、页大小与空间号
SELECT NAME, ROW_FORMAT, ZIP_PAGE_SIZE, SPACE, SPACE_TYPE
FROM information_schema.INNODB_TABLES
WHERE NAME LIKE 'dbtest72/%' ORDER BY NAME;

-- 3. 通过 TABLES 查看估算行数与数据长度
SELECT TABLE_NAME, ENGINE, ROW_FORMAT, TABLE_ROWS, DATA_LENGTH, CREATE_OPTIONS
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'dbtest72' ORDER BY TABLE_NAME;

-- 4. 查看实例默认行格式与页大小
SHOW VARIABLES LIKE 'innodb_default_row_format';
SHOW VARIABLES LIKE 'innodb_page_size';

-- 5. 表内记录读取验证（含长文本长度）
SELECT id, title, CHAR_LENGTH(content) AS content_len FROM row_dynamic ORDER BY id;
SELECT id, title, CHAR_LENGTH(content) AS content_len FROM row_compact ORDER BY id;
