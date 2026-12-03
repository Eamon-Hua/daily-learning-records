# MySQL 递归 CTE

记于 2026.12.01

CTE（Common Table Expression，公用表表达式）是 WITH 语句定义的临时结果集，只在该语句内有效。MySQL 8.0 起支持 CTE，含非递归 CTE 和递归 CTE（WITH RECURSIVE）。

## 语法

```sql
WITH [RECURSIVE] cte_name[(列名...)] AS (
    查询语句
)
SELECT ... FROM cte_name;
```

递归 CTE 结构：

```sql
WITH RECURSIVE cte_name(n) AS (
    锚点查询             -- 返回初始行，只执行一次
    UNION ALL
    递归查询             -- 引用 cte_name 本身，逐层执行直到返回空
)
SELECT * FROM cte_name;
```

递归部分必须满足：

- 必须有锚点查询和 UNION [ALL|DISTINCT]
- 递归查询只引用 CTE 一次，且不能在子查询里引用
- 必须有终止条件，否则无限递归
- 默认递归深度上限 1000，用 `SET cte_max_recursion_depth = 10000;` 调整（上限 4294967295）

## 递增数列

```sql
WITH RECURSIVE seq(n) AS (
    SELECT 1                       -- 锚点：n = 1
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 10   -- 递归：每次 +1，到 10 停止
)
SELECT n FROM seq;
-- 输出 1..10
```

UNION ALL 保留重复行（递归查询惯用），UNION 会去重但代价更大。

## 树形结构查询

邻接表（每行存 parent_id）是存储树形结构最常见的方式：

```sql
-- 建表
CREATE TABLE dept (
    id INT PRIMARY KEY,
    name VARCHAR(20),
    parent_id INT
);
INSERT INTO dept VALUES
(1, '总部', NULL),
(2, '技术部', 1), (3, '人事部', 1),
(4, '后端组', 2), (5, '前端组', 2),
(6, '招聘组', 3);

-- 从总部往下递归，带层级和排序路径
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
```

path 字段用于按层级顺序输出：字符串字典序保证父节点排在子节点前面。

## 反向查祖先链

```sql
WITH RECURSIVE ancestors AS (
    SELECT id, name, parent_id, 1 AS level FROM dept WHERE id = 5
    UNION ALL
    SELECT d.id, d.name, d.parent_id, a.level + 1
    FROM dept d JOIN ancestors a ON d.id = a.parent_id
)
SELECT * FROM ancestors;
-- 前端组 → 技术部 → 总部
```

## 与非递归 CTE 的对比

```sql
-- 非递归 CTE：一次性结果集，可读性写法
WITH expensive AS (
    SELECT dept_id, AVG(salary) avg_sal FROM emp GROUP BY dept_id
)
SELECT d.name, e.avg_sal FROM dept d JOIN expensive e ON d.id = e.dept_id;
```

## 注意事项

- 递归 CTE 结果类型由锚点查询决定，递归部分的类型必须兼容；锚点列宽太短会截断（用 CAST 扩宽）
- 大量递归会消耗 CPU 和内存，控制深度
- 递归 CTE 可用于生成连续日期、序号、按层级展开的树等场景
- CTE 只作用于紧随其后的单条语句，不能跨语句复用
