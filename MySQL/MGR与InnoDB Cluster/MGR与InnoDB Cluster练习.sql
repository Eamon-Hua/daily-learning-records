-- MGR 与 InnoDB Cluster 练习：组复制参数、成员状态视图与表结构前置条件检查
-- dbtest77
CREATE DATABASE IF NOT EXISTS dbtest77 DEFAULT CHARACTER SET utf8mb4;
USE dbtest77;

-- 1. 查看组复制核心参数
SHOW VARIABLES LIKE 'group_replication%';

-- 2. 组内成员状态与认证统计（单机未加入组时返回空集）
SELECT MEMBER_ID, MEMBER_HOST, MEMBER_PORT, MEMBER_STATE, MEMBER_ROLE
FROM performance_schema.replication_group_members;
SELECT CHANNEL_NAME, VIEW_ID, COUNT_TRANSACTIONS_IN_QUEUE,
	COUNT_TRANSACTIONS_CHECKED, COUNT_CONFLICTS_DETECTED
FROM performance_schema.replication_group_member_stats;

-- 3. MGR 要求业务表使用 InnoDB 且有显式主键
CREATE TABLE mgr_biz (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	biz_key VARCHAR(40) NOT NULL,
	payload VARCHAR(200) NOT NULL,
	PRIMARY KEY (id),
	UNIQUE KEY uk_biz_key (biz_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO mgr_biz(biz_key, payload) VALUES ('K001','数据1'),('K002','数据2');

-- 4. 检查表引擎与主键是否满足组复制要求
SELECT t.TABLE_NAME, t.ENGINE,
	MAX(CASE WHEN s.INDEX_NAME = 'PRIMARY' THEN 1 ELSE 0 END) AS has_primary_key
FROM information_schema.TABLES t
LEFT JOIN information_schema.STATISTICS s
	ON s.TABLE_SCHEMA = t.TABLE_SCHEMA AND s.TABLE_NAME = t.TABLE_NAME AND s.INDEX_NAME = 'PRIMARY'
WHERE t.TABLE_SCHEMA = 'dbtest77'
GROUP BY t.TABLE_NAME, t.ENGINE;

-- 5. 查看 binlog 行格式与事务依赖跟踪配置
SHOW VARIABLES LIKE 'binlog_format';
SHOW VARIABLES LIKE 'binlog_transaction_dependency_tracking';
