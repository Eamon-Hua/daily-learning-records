-- 窗口函数实战练习：排名、分组 TopN、累计求和、移动平均与环比
-- dbtest70
CREATE DATABASE IF NOT EXISTS dbtest70 DEFAULT CHARACTER SET utf8mb4;
USE dbtest70;

CREATE TABLE emp_window (
	id INT PRIMARY KEY AUTO_INCREMENT,
	dept VARCHAR(20) NOT NULL,
	name VARCHAR(20) NOT NULL,
	salary DECIMAL(10,2) NOT NULL,
	hire_date DATE NOT NULL,
	KEY idx_dept_salary (dept, salary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO emp_window(dept,name,salary,hire_date) VALUES
('技术部','张三',18000.00,'2023-03-01'),
('技术部','李四',18000.00,'2023-06-01'),
('技术部','王五',15000.00,'2024-01-15'),
('技术部','赵六',22000.00,'2022-09-01'),
('销售部','钱七',14000.00,'2023-11-20'),
('销售部','孙八',20000.00,'2022-05-10'),
('销售部','周九',20000.00,'2021-08-01');

-- 1. 三种序号函数对比（并列值的编号差异）
SELECT dept, name, salary,
	ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC, id) AS rn,
	RANK()       OVER (PARTITION BY dept ORDER BY salary DESC) AS rk,
	DENSE_RANK() OVER (PARTITION BY dept ORDER BY salary DESC) AS drk
FROM emp_window ORDER BY dept, salary DESC, id;

-- 2. 分组 TopN：每部门薪资最高的 2 条记录
SELECT dept, name, salary, rn FROM (
	SELECT dept, name, salary,
		ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC, id) AS rn
	FROM emp_window
) t WHERE rn <= 2 ORDER BY dept, rn;

-- 3. 并列第一全部保留
SELECT dept, name, salary FROM (
	SELECT dept, name, salary, RANK() OVER (PARTITION BY dept ORDER BY salary DESC) AS rk
	FROM emp_window
) t WHERE rk = 1 ORDER BY dept;

-- 4. 偏移函数：同部门按入职日期排，取前一名薪资做差额
SELECT dept, name, hire_date, salary,
	LAG(salary, 1, 0.00) OVER (PARTITION BY dept ORDER BY hire_date, id) AS prev_salary,
	salary - LAG(salary, 1, 0.00) OVER (PARTITION BY dept ORDER BY hire_date, id) AS diff
FROM emp_window ORDER BY dept, hire_date;

-- 5. 首值、末值与等分桶（LAST_VALUE 显式指定完整 frame）
SELECT dept, name, salary,
	FIRST_VALUE(salary) OVER w AS first_sal,
	LAST_VALUE(salary) OVER w AS last_sal,
	NTILE(2) OVER (ORDER BY salary DESC, id) AS bucket
FROM emp_window
WINDOW w AS (PARTITION BY dept ORDER BY salary DESC, id ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING)
ORDER BY dept, salary DESC;

CREATE TABLE dept_month (
	id INT PRIMARY KEY AUTO_INCREMENT,
	dept VARCHAR(20) NOT NULL,
	month CHAR(7) NOT NULL,
	amount DECIMAL(12,2) NOT NULL,
	UNIQUE KEY uk_dept_month (dept, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO dept_month(dept,month,amount) VALUES
('技术部','2026-01',10000.00),('技术部','2026-02',12000.00),('技术部','2026-03',15000.00),
('销售部','2026-01',20000.00),('销售部','2026-02',18000.00),('销售部','2026-03',24000.00);

-- 6. 累计求和、3 期移动平均与环比
SELECT dept, month, amount,
	SUM(amount) OVER (PARTITION BY dept ORDER BY month ROWS UNBOUNDED PRECEDING) AS running_sum,
	ROUND(AVG(amount) OVER (PARTITION BY dept ORDER BY month ROWS BETWEEN 2 PRECEDING AND CURRENT ROW),2) AS ma3,
	ROUND((amount - LAG(amount,1) OVER (PARTITION BY dept ORDER BY month)) / NULLIF(LAG(amount,1) OVER (PARTITION BY dept ORDER BY month),0),4) AS mom
FROM dept_month ORDER BY dept, month;

-- 7. 占部门总额比例
SELECT dept, month, amount,
	ROUND(amount / SUM(amount) OVER (PARTITION BY dept) * 100, 2) AS pct
FROM dept_month ORDER BY dept, month;
