-- 递归 CTE 练习：数列生成、树形结构上下递归、非递归 CTE
-- dbtest39
USE dbtest39;

-- 1. 生成 1-10 的数列
WITH RECURSIVE seq(n) AS (
	SELECT 1
	UNION ALL
	SELECT n + 1 FROM seq WHERE n < 10
)
SELECT n FROM seq;

-- 2. 树形结构数据
CREATE TABLE dept(
	id INT PRIMARY KEY,
	name VARCHAR(20),
	parent_id INT
);
INSERT INTO dept VALUES
(1, '总部', NULL),
(2, '技术部', 1), (3, '人事部', 1),
(4, '后端组', 2), (5, '前端组', 2),
(6, '招聘组', 3);

-- 3. 从上往下查整棵树，带层级与路径
WITH RECURSIVE dept_tree AS (
	SELECT id, name, parent_id, 1 AS level,
		CAST(id AS CHAR(200)) AS path
	FROM dept WHERE parent_id IS NULL
	UNION ALL
	SELECT d.id, d.name, d.parent_id, t.level + 1,
		CONCAT(t.path, ',', d.id)
	FROM dept d JOIN dept_tree t ON d.parent_id = t.id
)
SELECT id, name, level, path FROM dept_tree ORDER BY path;

-- 4. 从下往上查祖先链
WITH RECURSIVE ancestors AS (
	SELECT id, name, parent_id, 1 AS level FROM dept WHERE id = 5
	UNION ALL
	SELECT d.id, d.name, d.parent_id, a.level + 1
	FROM dept d JOIN ancestors a ON d.id = a.parent_id
)
SELECT id, name, level FROM ancestors ORDER BY level;

-- 5. 生成日期序列（日期递归）
WITH RECURSIVE dates(d) AS (
	SELECT DATE('2026-12-01')
	UNION ALL
	SELECT DATE_ADD(d, INTERVAL 1 DAY) FROM dates WHERE d < '2026-12-05'
)
SELECT d FROM dates;

-- 6. 非递归 CTE：部门平均工资
CREATE TABLE emp(id INT PRIMARY KEY, dept_id INT, salary DOUBLE(10,2));
INSERT INTO emp VALUES(1, 2, 10000), (2, 2, 12000), (3, 4, 8000);
WITH avg_sal AS (
	SELECT dept_id, AVG(salary) AS avg_salary FROM emp GROUP BY dept_id
)
SELECT d.name, a.avg_salary FROM dept d JOIN avg_sal a ON d.id = a.dept_id;

-- 7. 递归深度限制查看
SHOW VARIABLES LIKE 'cte_max_recursion_depth';
