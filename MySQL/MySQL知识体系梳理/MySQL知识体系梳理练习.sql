-- MySQL 知识体系梳理练习：元数据巡检、索引冗余检查、库表规范与配置核对
-- dbtest69
CREATE DATABASE IF NOT EXISTS dbtest69 DEFAULT CHARACTER SET utf8mb4;
USE dbtest69;

CREATE TABLE meta_student (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	student_no VARCHAR(20) NOT NULL,
	name VARCHAR(30) NOT NULL,
	dept VARCHAR(20) NOT NULL,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	UNIQUE KEY uk_student_no (student_no),
	KEY idx_dept (dept)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生元数据表';

CREATE TABLE meta_score (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	student_id BIGINT UNSIGNED NOT NULL,
	course VARCHAR(30) NOT NULL,
	score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
	PRIMARY KEY (id),
	KEY idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩元数据表';

INSERT INTO meta_student(student_no,name,dept) VALUES
('S001','张三','技术部'),('S002','李四','销售部');
INSERT INTO meta_score(student_id,course,score) VALUES (1,'数据库',92.00),(2,'Java',88.00);

-- 1. 表级巡检：引擎、行数、字符集、注释
SELECT TABLE_NAME, ENGINE, TABLE_ROWS, TABLE_COLLATION, TABLE_COMMENT
FROM information_schema.TABLES WHERE TABLE_SCHEMA='dbtest69' ORDER BY TABLE_NAME;

-- 2. 列级巡检：类型、是否允许 NULL、默认值、注释
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, COLUMN_COMMENT
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='dbtest69'
ORDER BY TABLE_NAME, ORDINAL_POSITION;

-- 3. 索引巡检：索引列顺序与唯一性
SELECT TABLE_NAME, INDEX_NAME, NON_UNIQUE, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS cols
FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='dbtest69'
GROUP BY TABLE_NAME, INDEX_NAME, NON_UNIQUE ORDER BY TABLE_NAME, INDEX_NAME;

-- 4. 无主键表检查（应返回空集）
SELECT t.TABLE_NAME FROM information_schema.TABLES t
LEFT JOIN information_schema.STATISTICS s
  ON s.TABLE_SCHEMA=t.TABLE_SCHEMA AND s.TABLE_NAME=t.TABLE_NAME AND s.INDEX_NAME='PRIMARY'
WHERE t.TABLE_SCHEMA='dbtest69' AND s.INDEX_NAME IS NULL;

-- 5. 未使用索引检查
SELECT object_name, index_name FROM sys.schema_unused_indexes WHERE object_schema='dbtest69';

-- 6. 关键运行配置核对
SELECT @@version AS mysql_version,
	@@transaction_isolation,
	@@innodb_buffer_pool_size / 1024 / 1024 AS buffer_pool_mb,
	@@innodb_flush_log_at_trx_commit,
	@@long_query_time,
	@@slow_query_log,
	@@log_bin;

-- 7. 关联查询验证表间外键逻辑（应用层保证）
SELECT s.student_no, s.name, sc.course, sc.score
FROM meta_student s JOIN meta_score sc ON sc.student_id = s.id ORDER BY s.id;
