-- 数据迁移练习：结构比对、数据校验、字符集转换与迁移演练
-- dbtest61
CREATE DATABASE IF NOT EXISTS dbtest61 DEFAULT CHARACTER SET utf8mb4;
USE dbtest61;

-- 1. 源表（模拟旧库数据）
CREATE TABLE src_emp (
	id INT PRIMARY KEY AUTO_INCREMENT,
	emp_no VARCHAR(20) NOT NULL,
	name VARCHAR(30) NOT NULL,
	dept VARCHAR(20),
	salary DECIMAL(10,2),
	UNIQUE KEY uk_emp_no (emp_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO src_emp(emp_no,name,dept,salary) VALUES
('E001','张三','技术部',12000.00),('E002','李四','销售部',9500.00),('E003','王五','技术部',13500.00);

-- 2. 目标表（模拟新库，结构需与源表一致）
CREATE TABLE dst_emp (
	id INT PRIMARY KEY AUTO_INCREMENT,
	emp_no VARCHAR(20) NOT NULL,
	name VARCHAR(30) NOT NULL,
	dept VARCHAR(20),
	salary DECIMAL(10,2),
	UNIQUE KEY uk_emp_no (emp_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 逻辑迁移：按显式列名导入
INSERT INTO dst_emp(id, emp_no, name, dept, salary)
SELECT id, emp_no, name, dept, salary FROM src_emp ORDER BY id;

-- 4. 迁移校验：行数、金额汇总、逐表 CHECKSUM
SELECT 'src_emp' AS tbl, COUNT(*) AS rows_cnt, SUM(salary) AS salary_sum FROM src_emp
UNION ALL
SELECT 'dst_emp', COUNT(*) AS rows_cnt, SUM(salary) AS salary_sum FROM dst_emp;

CHECKSUM TABLE src_emp, dst_emp;

-- 5. 结构比对：列定义与索引定义
SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, CHARACTER_SET_NAME, COLLATION_NAME
FROM information_schema.COLUMNS WHERE TABLE_SCHEMA='dbtest61'
ORDER BY TABLE_NAME, ORDINAL_POSITION;

SELECT TABLE_NAME, INDEX_NAME, GROUP_CONCAT(COLUMN_NAME ORDER BY SEQ_IN_INDEX) AS cols
FROM information_schema.STATISTICS WHERE TABLE_SCHEMA='dbtest61'
GROUP BY TABLE_NAME, INDEX_NAME ORDER BY TABLE_NAME, INDEX_NAME;

-- 6. 增量追平演练：源端新增一条后补迁
INSERT INTO src_emp(emp_no,name,dept,salary) VALUES ('E004','赵六','技术部',14000.00);
INSERT INTO dst_emp(id,emp_no,name,dept,salary)
SELECT id,emp_no,name,dept,salary FROM src_emp
WHERE id > (SELECT MAX(id) FROM dst_emp);
SELECT COUNT(*) AS after_incremental FROM dst_emp;

-- 7. 跨版本与字符集检查（命令以注释保留）
-- mysqldump -u user -p --single-transaction --routines --events --triggers --set-gtid-purged=OFF --databases dbtest61 > dbtest61.sql
-- mysql -u user -p --default-character-set=utf8mb4 < dbtest61.sql
-- xtrabackup --backup --target-dir=/backup/full && xtrabackup --prepare --target-dir=/backup/full
SELECT @@version AS target_version, @@character_set_server, @@collation_server;
