-- 综合实战练习：多表联查 + 分组统计 + 窗口函数
-- dbtest47
CREATE DATABASE IF NOT EXISTS dbtest47 DEFAULT CHARACTER SET utf8mb4;
USE dbtest47;

CREATE TABLE dept(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20)
);
CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20),
	dept_id INT,
	salary DECIMAL(10,2),
	hire_date DATE
);
CREATE TABLE sal_record(
	id INT PRIMARY KEY AUTO_INCREMENT,
	emp_id INT,
	amount DECIMAL(10,2),
	month VARCHAR(7)
);

INSERT INTO dept(name) VALUES('技术部'),('销售部'),('人事部');
INSERT INTO emp(name,dept_id,salary,hire_date) VALUES
('张三',1,12000,'2024-01-10'),
('李四',1,15000,'2023-05-20'),
('王五',1,9000,'2025-03-01'),
('赵六',2,8000,'2024-08-15'),
('钱七',2,11000,'2022-11-11'),
('孙八',3,7000,'2025-06-30');
INSERT INTO sal_record(emp_id,amount,month) VALUES
(1,12000,'2026-11'),(2,15000,'2026-11'),(3,9000,'2026-11'),
(4,8000,'2026-11'),(5,11000,'2026-11'),(6,7000,'2026-11');

-- 1. 内连接：员工 + 部门名
SELECT e.name, d.name AS dept, e.salary
FROM emp e INNER JOIN dept d ON e.dept_id = d.id;

-- 2. 左连接：每个部门人数（含无员工部门）
SELECT d.name AS dept, COUNT(e.id) AS 人数
FROM dept d LEFT JOIN emp e ON e.dept_id = d.id
GROUP BY d.id, d.name;

-- 3. 三表联查：员工 + 部门 + 本月工资
SELECT e.name, d.name dept, r.amount, r.month
FROM emp e
JOIN dept d ON e.dept_id = d.id
JOIN sal_record r ON r.emp_id = e.id AND r.month = '2026-11';

-- 4. 分组统计：部门人数 >= 2 的均薪与最高薪
SELECT dept_id, COUNT(*) 人数, ROUND(AVG(salary),2) 均薪, MAX(salary) 最高
FROM emp GROUP BY dept_id HAVING COUNT(*) >= 2 ORDER BY 人数 DESC;

-- 5. 窗口函数：部门内薪资排名（三种排名对比）
SELECT name, dept_id, salary,
  ROW_NUMBER() OVER (PARTITION BY dept_id ORDER BY salary DESC) rn,
  RANK()        OVER (PARTITION BY dept_id ORDER BY salary DESC) rk,
  DENSE_RANK()  OVER (PARTITION BY dept_id ORDER BY salary DESC) dr
FROM emp;

-- 6. 各部门薪资第一名
SELECT * FROM (
  SELECT name, dept_id, salary,
    ROW_NUMBER() OVER (PARTITION BY dept_id ORDER BY salary DESC) rn
  FROM emp
) t WHERE rn = 1;

-- 7. 累计求和 + 与前一行差值
SELECT name, dept_id, salary,
  SUM(salary) OVER (PARTITION BY dept_id ORDER BY hire_date ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) 累计,
  salary - LAG(salary,1,salary) OVER (PARTITION BY dept_id ORDER BY hire_date) 环比
FROM emp;
