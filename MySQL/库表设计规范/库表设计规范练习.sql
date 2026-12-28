-- 库表设计规范练习：命名、最小类型、DECIMAL、NOT NULL、索引命名、范式与冗余
-- dbtest60
CREATE DATABASE IF NOT EXISTS dbtest60 DEFAULT CHARACTER SET utf8mb4;
USE dbtest60;

-- 1. 规范建表：审计字段、最小类型、DECIMAL、唯一索引与普通索引命名
CREATE TABLE t_student (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '学生ID',
	student_no VARCHAR(20) NOT NULL COMMENT '学号',
	name VARCHAR(30) NOT NULL COMMENT '姓名',
	age TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '年龄',
	is_active TINYINT NOT NULL DEFAULT 1 COMMENT '1在读 0离校',
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	UNIQUE KEY uk_student_no (student_no),
	KEY idx_age (age)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

CREATE TABLE t_course (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	course_name VARCHAR(50) NOT NULL,
	credit TINYINT UNSIGNED NOT NULL DEFAULT 0,
	PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 2. 第三范式：选课关系表只存两表主键与成绩，不冗余课程名与学生姓名
CREATE TABLE t_student_course (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	student_id BIGINT UNSIGNED NOT NULL,
	course_id BIGINT UNSIGNED NOT NULL,
	score DECIMAL(5,2) NOT NULL DEFAULT 0.00,
	PRIMARY KEY (id),
	UNIQUE KEY uk_student_course (student_id, course_id),
	KEY idx_course_id (course_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课成绩表';

INSERT INTO t_student(student_no,name,age) VALUES
('2026001','张三',20),('2026002','李四',21),('2026003','王五',19);
INSERT INTO t_course(course_name,credit) VALUES
('数据库原理',4),('Java程序设计',3);
INSERT INTO t_student_course(student_id,course_id,score) VALUES
(1,1,92.50),(1,2,88.00),(2,1,79.00);

-- 3. 反范式：订单表冗余商品名称快照，避免查询订单时 JOIN 商品表
CREATE TABLE t_product (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	product_name VARCHAR(50) NOT NULL,
	price DECIMAL(10,2) NOT NULL,
	PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

CREATE TABLE t_order (
	id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
	order_no VARCHAR(32) NOT NULL,
	product_id BIGINT UNSIGNED NOT NULL,
	product_name_snapshot VARCHAR(50) NOT NULL COMMENT '商品名称冗余快照',
	unit_price DECIMAL(10,2) NOT NULL COMMENT '下单时单价快照',
	total_amount DECIMAL(12,2) NOT NULL,
	status TINYINT NOT NULL DEFAULT 0,
	is_deleted TINYINT NOT NULL DEFAULT 0,
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
	update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	PRIMARY KEY (id),
	UNIQUE KEY uk_order_no (order_no),
	KEY idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

INSERT INTO t_product(product_name,price) VALUES ('机械键盘',399.00);
INSERT INTO t_order(order_no,product_id,product_name_snapshot,unit_price,total_amount)
VALUES ('ORD20261214001',1,'机械键盘',399.00,399.00);

-- 4. 查看表结构信息，核对类型、字符集、注释与索引
SELECT TABLE_NAME, TABLE_COMMENT, ENGINE, TABLE_COLLATION
FROM information_schema.TABLES WHERE TABLE_SCHEMA='dbtest60' ORDER BY TABLE_NAME;

SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, COLUMN_COMMENT
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='dbtest60' AND TABLE_NAME='t_order'
ORDER BY ORDINAL_POSITION;

SELECT INDEX_NAME, COLUMN_NAME, NON_UNIQUE
FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='dbtest60' AND TABLE_NAME='t_order'
ORDER BY INDEX_NAME, SEQ_IN_INDEX;

-- 5. 原子性验证：逗号分隔多值违反 1NF，应拆为关联表（上方 t_student_course）
SELECT s.name, c.course_name, sc.score
FROM t_student_course sc
JOIN t_student s ON s.id = sc.student_id
JOIN t_course c ON c.id = sc.course_id
ORDER BY s.id, c.id;

SELECT order_no, product_name_snapshot, unit_price, total_amount FROM t_order;
