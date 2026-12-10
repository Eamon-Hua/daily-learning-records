-- 表设计练习：字段类型选择、字符集 utf8mb4、NOT NULL、注释
-- dbtest55
CREATE DATABASE IF NOT EXISTS dbtest55 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE dbtest55;

-- 1. 合理设计一张用户表：小类型、金额 DECIMAL、utf8mb4、NOT NULL、注释
CREATE TABLE user_info(
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键,自增',
	username VARCHAR(30) NOT NULL COMMENT '用户名',
	age TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '年龄',
	gender TINYINT(1) NOT NULL DEFAULT 0 COMMENT '0未知 1男 2女',
	phone CHAR(11) NOT NULL DEFAULT '' COMMENT '手机号,定长',
	balance DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '余额,定点数避免精度丢失',
	status ENUM('正常','冻结','注销') NOT NULL DEFAULT '正常' COMMENT '状态枚举',
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
	update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
	PRIMARY KEY (id),
	UNIQUE KEY uk_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户信息表';

-- 2. 插入含 emoji 的数据（utf8mb4 才能存 4 字节字符）
INSERT INTO user_info(username, age, phone, balance) VALUES
('张三', 25, '13800138000', 1234.56),
('小明😀', 20, '13900139000', 0.00);

SELECT * FROM user_info;

-- 3. 查看表的字符集与排序规则
SHOW CREATE TABLE user_info;

-- 4. 查看库级字符集
SELECT DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME
FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = 'dbtest55';

-- 5. 对比：utf8mb3 存 emoji 会报错（演示用，注释掉避免中断）
-- CREATE TABLE t_bad(name VARCHAR(20) CHARACTER SET utf8mb3);
-- INSERT INTO t_bad VALUES('😀');   -- ERROR 1366 Incorrect string value

-- 6. 字符集/排序规则相关变量
SHOW VARIABLES LIKE 'character_set_server';
SHOW VARIABLES LIKE 'collation_server';
