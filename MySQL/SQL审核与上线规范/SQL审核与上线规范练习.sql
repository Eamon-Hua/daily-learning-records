-- SQL 审核与上线规范练习：执行计划预检、分批 DML 与索引冗余核对
-- dbtest79
CREATE DATABASE IF NOT EXISTS dbtest79 DEFAULT CHARACTER SET utf8mb4;
USE dbtest79;

CREATE TABLE audit_task (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	task_no VARCHAR(40) NOT NULL,
	status TINYINT NOT NULL DEFAULT 0,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	UNIQUE KEY uk_task_no (task_no),
	KEY idx_status (status),
	KEY idx_status_id (status, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO audit_task(task_no, status)
SELECT CONCAT('T-', LPAD(n, 5, '0')), n % 3
FROM (SELECT ROW_NUMBER() OVER () AS n FROM information_schema.COLUMNS LIMIT 300) s;

-- 1. 上线前执行计划预检：确认走索引且扫描行数可控
EXPLAIN SELECT id, task_no FROM audit_task WHERE status = 1 AND id > 100 ORDER BY id LIMIT 20;

-- 2. 带索引条件的更新：先统计命中行数再执行
SELECT COUNT(*) AS affected_rows FROM audit_task WHERE status = 0 AND id <= 50;
UPDATE audit_task SET status = 2 WHERE status = 0 AND id <= 50;

-- 3. 分批 DML 模板：按主键区间控制单批影响行数
UPDATE audit_task SET status = 3 WHERE id > 100 AND id <= 150 AND status = 1;
SELECT ROW_COUNT() AS batch_affected;

-- 4. Online DDL：末尾加列可使用 INSTANT/INPLACE 避免阻塞写入
ALTER TABLE audit_task ALGORITHM=INSTANT, ADD COLUMN remark VARCHAR(100) NULL DEFAULT NULL COMMENT '备注';

-- 5. 索引冗余核对：idx_status 是 idx_status_id 的最左前缀，属于冗余候选
SELECT TABLE_NAME, INDEX_NAME, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS cols
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'dbtest79' AND TABLE_NAME = 'audit_task'
GROUP BY TABLE_NAME, INDEX_NAME ORDER BY INDEX_NAME;

-- 6. 查看等待元数据锁的会话与锁等待概况
SELECT THREAD_ID, EVENT_NAME, SOURCE, TIMER_WAIT / 1000000000000 AS wait_sec
FROM performance_schema.events_waits_current WHERE EVENT_NAME LIKE 'wait/metadata/%';
