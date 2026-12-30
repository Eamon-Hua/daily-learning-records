-- 临时表与内存表调优练习：内部临时表观测、索引消除临时表与 MEMORY 表限制
-- dbtest82
CREATE DATABASE IF NOT EXISTS dbtest82 DEFAULT CHARACTER SET utf8mb4;
USE dbtest82;

CREATE TABLE tmp_sales (
	id INT PRIMARY KEY AUTO_INCREMENT,
	dept VARCHAR(20) NOT NULL,
	sale_date DATE NOT NULL,
	amount DECIMAL(10,2) NOT NULL,
	KEY idx_dept_date (dept, sale_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO tmp_sales(dept,sale_date,amount) VALUES
('技术部','2026-01-05',120.00),('技术部','2026-02-05',180.00),
('销售部','2026-01-05',300.00),('销售部','2026-02-05',260.00),
('技术部','2026-03-05',240.00),('销售部','2026-03-05',410.00);

-- 1. 查看临时表相关参数与创建计数基线
SHOW VARIABLES LIKE 'tmp_table_size';
SHOW VARIABLES LIKE 'max_heap_table_size';
SHOW VARIABLES LIKE 'internal_tmp_mem_storage_engine';
SHOW VARIABLES LIKE 'temptable_max_ram';
SHOW GLOBAL STATUS LIKE 'Created_tmp%';

-- 2. 无索引可用，触发 Using temporary 与 Using filesort
EXPLAIN SELECT DATE_FORMAT(sale_date, '%Y-%m') AS ym, SUM(amount) AS total
FROM tmp_sales GROUP BY DATE_FORMAT(sale_date, '%Y-%m') ORDER BY total DESC;
SELECT DATE_FORMAT(sale_date, '%Y-%m') AS ym, SUM(amount) AS total
FROM tmp_sales GROUP BY DATE_FORMAT(sale_date, '%Y-%m') ORDER BY total DESC;

-- 3. 用索引列分组，消除临时表
EXPLAIN SELECT dept, COUNT(*) AS cnt, SUM(amount) AS total
FROM tmp_sales GROUP BY dept;
SELECT dept, COUNT(*) AS cnt, SUM(amount) AS total FROM tmp_sales GROUP BY dept;

-- 4. UNION ALL 不产生去重临时表，UNION 会去重
EXPLAIN SELECT dept FROM tmp_sales WHERE id <= 3 UNION ALL SELECT dept FROM tmp_sales WHERE id > 3;
EXPLAIN SELECT dept FROM tmp_sales WHERE id <= 3 UNION SELECT dept FROM tmp_sales WHERE id > 3;

-- 5. 查看执行后的临时表计数变化
SHOW GLOBAL STATUS LIKE 'Created_tmp%';

-- 6. MEMORY 引擎临时汇总表：表级锁、重启丢失、支持 BTREE 索引
CREATE TABLE tmp_cache (
	dept VARCHAR(20) NOT NULL,
	total DECIMAL(12,2) NOT NULL,
	PRIMARY KEY (dept)
) ENGINE=MEMORY DEFAULT CHARSET=utf8mb4;
INSERT INTO tmp_cache(dept,total) SELECT dept, SUM(amount) FROM tmp_sales GROUP BY dept;
SELECT * FROM tmp_cache ORDER BY dept;
