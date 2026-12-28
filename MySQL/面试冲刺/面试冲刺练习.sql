-- 面试冲刺练习：分组TopN、连续登录、行转列、去重、断号查找、库存条件更新
-- dbtest68
CREATE DATABASE IF NOT EXISTS dbtest68 DEFAULT CHARACTER SET utf8mb4;
USE dbtest68;

CREATE TABLE emp (
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(20) NOT NULL,
	dept VARCHAR(20),
	salary INT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO emp(name,dept,salary) VALUES
('张三','技术部',15000),('李四','技术部',15000),('王五','技术部',12000),
('赵六','销售部',13000),('钱七','销售部',11000);

-- 1. 每组 TopN（DENSE_RANK 保留并列）
SELECT dept, name, salary, rk FROM (
	SELECT dept, name, salary,
		DENSE_RANK() OVER (PARTITION BY dept ORDER BY salary DESC) AS rk
	FROM emp
) t WHERE rk = 1 ORDER BY dept;

-- 2. 连续登录 >= 3 天（日期减行号分组）
CREATE TABLE login_log (
	user_id INT NOT NULL,
	login_date DATE NOT NULL,
	PRIMARY KEY (user_id, login_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO login_log VALUES
(1,'2026-12-01'),(1,'2026-12-02'),(1,'2026-12-03'),(1,'2026-12-05'),
(2,'2026-12-01'),(2,'2026-12-03'),(2,'2026-12-04'),(2,'2026-12-05');

SELECT user_id, COUNT(*) AS continuous_days, MIN(login_date) AS start_date
FROM (
	SELECT user_id, login_date,
		DATE_SUB(login_date, INTERVAL ROW_NUMBER() OVER (PARTITION BY user_id ORDER BY login_date) DAY) AS grp
	FROM login_log
) t
GROUP BY user_id, grp HAVING COUNT(*) >= 3;

-- 3. 行转列（条件聚合）
CREATE TABLE score (
	user_id INT NOT NULL,
	subject VARCHAR(20) NOT NULL,
	score INT NOT NULL,
	PRIMARY KEY (user_id, subject)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO score VALUES (1,'数学',90),(1,'语文',85),(2,'数学',78),(2,'语文',92);

SELECT user_id,
	SUM(CASE WHEN subject='数学' THEN score ELSE 0 END) AS math,
	SUM(CASE WHEN subject='语文' THEN score ELSE 0 END) AS chinese
FROM score GROUP BY user_id ORDER BY user_id;

-- 4. 去重保留最新一条
CREATE TABLE t_record (
	id INT PRIMARY KEY AUTO_INCREMENT,
	biz_key VARCHAR(20) NOT NULL,
	val VARCHAR(20),
	update_time DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
INSERT INTO t_record(biz_key,val,update_time) VALUES
('K1','旧值','2026-12-01 10:00:00'),('K1','新值','2026-12-02 10:00:00'),
('K2','唯一','2026-12-02 11:00:00');

SELECT id, biz_key, val, update_time FROM (
	SELECT *, ROW_NUMBER() OVER (PARTITION BY biz_key ORDER BY update_time DESC) AS rn
	FROM t_record
) t WHERE rn = 1 ORDER BY biz_key;

-- 5. 断号查找（LEAD 窗口函数）
CREATE TABLE seq_t (id INT PRIMARY KEY);
INSERT INTO seq_t VALUES (1),(2),(3),(7),(8);
SELECT cur_id, next_id FROM (
	SELECT id AS cur_id, LEAD(id) OVER (ORDER BY id) AS next_id FROM seq_t
) t WHERE next_id - cur_id > 1;

-- 6. 高并发扣库存：条件更新保证不超卖
CREATE TABLE stock (id INT PRIMARY KEY, qty INT NOT NULL);
INSERT INTO stock VALUES (1, 2);
UPDATE stock SET qty = qty - 1 WHERE id = 1 AND qty > 0;
SELECT ROW_COUNT() AS deducted;   -- 1
UPDATE stock SET qty = qty - 1 WHERE id = 1 AND qty > 0;
SELECT ROW_COUNT() AS deducted;   -- 1
UPDATE stock SET qty = qty - 1 WHERE id = 1 AND qty > 0;
SELECT ROW_COUNT() AS deducted;   -- 0，库存不足
SELECT * FROM stock;

-- 7. 事务与锁相关参数回顾
SELECT @@transaction_isolation, @@innodb_lock_wait_timeout;
