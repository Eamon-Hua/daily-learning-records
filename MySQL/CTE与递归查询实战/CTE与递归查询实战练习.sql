-- CTE 与递归查询实战练习：组织架构向下/向上遍历、路径与层级、递归深度限制
-- dbtest71
CREATE DATABASE IF NOT EXISTS dbtest71 DEFAULT CHARACTER SET utf8mb4;
USE dbtest71;

CREATE TABLE org_emp (
	id INT PRIMARY KEY,
	name VARCHAR(30) NOT NULL,
	parent_id INT NULL,
	KEY idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO org_emp(id,name,parent_id) VALUES
(1,'总经理',NULL),
(2,'技术总监',1),(3,'销售总监',1),
(4,'Java组长',2),(5,'DBA组长',2),
(6,'开发A',4),(7,'开发B',4),(8,'DBA甲',5),
(9,'销售一组',3),(10,'销售员甲',9);

-- 1. 非递归 CTE：先汇总各直接上级下属人数，再连姓名
WITH direct_cnt AS (
	SELECT parent_id, COUNT(*) AS cnt FROM org_emp WHERE parent_id IS NOT NULL GROUP BY parent_id
)
SELECT e.id, e.name, COALESCE(d.cnt,0) AS direct_subordinates
FROM org_emp e LEFT JOIN direct_cnt d ON d.parent_id = e.id ORDER BY e.id;

-- 2. 从总经理向下遍历整棵树，带层级与路径
WITH RECURSIVE org_tree AS (
	SELECT id, name, parent_id, 0 AS depth, CAST(name AS CHAR(500)) AS path
	FROM org_emp WHERE id = 1
	UNION ALL
	SELECT c.id, c.name, c.parent_id, t.depth + 1, CONCAT(t.path, ' -> ', c.name)
	FROM org_emp c JOIN org_tree t ON c.parent_id = t.id
)
SELECT id, name, depth, path FROM org_tree ORDER BY depth, id;

-- 3. 从叶子向上查祖先链
WITH RECURSIVE ancestors AS (
	SELECT id, name, parent_id, 0 AS step FROM org_emp WHERE id = 10
	UNION ALL
	SELECT p.id, p.name, p.parent_id, a.step + 1
	FROM org_emp p JOIN ancestors a ON p.id = a.parent_id
)
SELECT id, name, step FROM ancestors ORDER BY step DESC;

-- 4. 统计每个节点的总下属数（含间接下属）
WITH RECURSIVE org_tree AS (
	SELECT id, parent_id FROM org_emp
	UNION ALL
	SELECT c.id, t.parent_id FROM org_emp c JOIN org_tree t ON c.parent_id = t.id
)
SELECT p.id, p.name, COUNT(t.id) - 1 AS total_descendants
FROM org_emp p LEFT JOIN org_tree t ON t.parent_id = p.id
GROUP BY p.id, p.name ORDER BY p.id;

-- 5. 生成连续日期序列（数值/日期递推）
WITH RECURSIVE seq AS (
	SELECT 1 AS n
	UNION ALL
	SELECT n + 1 FROM seq WHERE n < 5
)
SELECT n, DATE_ADD('2026-12-01', INTERVAL n - 1 DAY) AS d FROM seq;

-- 6. 递归深度上限演示：把上限调小后执行超过层数的递归会报 3636
SET SESSION cte_max_recursion_depth = 10;
-- 下列语句会失败，仅作验证，运行整份脚本时保持注释
-- WITH RECURSIVE deep AS (SELECT 1 AS n UNION ALL SELECT n + 1 FROM deep) SELECT MAX(n) FROM deep;
SELECT @@session.cte_max_recursion_depth AS max_depth;
SET SESSION cte_max_recursion_depth = DEFAULT;
