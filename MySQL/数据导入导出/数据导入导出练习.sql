-- 数据导入导出练习：SELECT INTO OUTFILE 导出、LOAD DATA INFILE 导入
-- dbtest46
USE dbtest46;

-- 1. 查看 secure_file_priv（决定导入导出能用的目录）
SHOW VARIABLES LIKE 'secure_file_priv';
SHOW VARIABLES LIKE 'local_infile';

-- 2. 准备数据
CREATE TABLE emp(
	id INT PRIMARY KEY,
	name VARCHAR(20),
	salary DOUBLE(10,2)
);
INSERT INTO emp VALUES(1, '张三', 5000), (2, '李四', 8000), (3, '王五', 12000);

-- 3. 导出到 CSV（路径必须在 secure_file_priv 指定的目录内）
-- 下面路径按实际环境改，输出文件不能已存在
SELECT id, name, salary INTO OUTFILE 'C:/Users/ktl/WorkBuddy/automation-2026-11-18-16-29-30/_work/mysqltest/files/emp_out.csv'
FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
FROM emp;

-- 4. 从 CSV 导入到新表
CREATE TABLE emp_copy(
	id INT PRIMARY KEY,
	name VARCHAR(20),
	salary DOUBLE(10,2)
);
LOAD DATA INFILE 'C:/Users/ktl/WorkBuddy/automation-2026-11-18-16-29-30/_work/mysqltest/files/emp_out.csv'
INTO TABLE emp_copy
FIELDS TERMINATED BY ',' OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
(id, name, salary);
SELECT * FROM emp_copy;

-- 5. 跳过表头导入（文件第一行是标题时，先准备好带表头的文件再执行）
-- LOAD DATA INFILE 'C:/Users/ktl/WorkBuddy/automation-2026-11-18-16-29-30/_work/mysqltest/files/emp_with_header.csv'
-- INTO TABLE emp_copy
-- FIELDS TERMINATED BY ','
-- IGNORE 1 LINES
-- (id, name, salary);

-- 6. 条件导入：用户变量转换字段
-- LOAD DATA INFILE '...' INTO TABLE emp (@id, @name, @sal)
-- SET id = @id, name = @name, salary = @sal + 100;

-- 7. 注意：SELECT INTO OUTFILE 的目标文件不能已存在，重复执行报 1086 错误
-- 需要先删除文件再导出
