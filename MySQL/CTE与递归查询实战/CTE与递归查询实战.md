# MySQL CTE 与递归查询实战：组织架构、路径展开与递归限制

记于 2026.12.21

## 非递归 CTE

```sql
WITH cte_name (col1, col2) AS (SELECT ...)
SELECT ... FROM cte_name;
```

- CTE 只在单条语句（SELECT/UPDATE/DELETE）内有效，语句执行结束即消失。
- 可出现在语句开头、子查询开头，也可被后续 CTE 引用；多个 CTE 用逗号分隔。
- 列名可在 CTE 名称后显式声明，列数必须与查询结果一致。
- 优化器对只被引用一次的 CTE 默认做 MERGE（合并进外层查询），多次引用或含聚合/窗口函数时倾向物化为临时表；可用 `/*+ MERGE(cte_name) */` 或 `/*+ NO_MERGE(cte_name) */` 干预。

## 递归 CTE 结构

```sql
WITH RECURSIVE cte_name AS (
    锚成员：返回递归起点，不引用 cte_name
    UNION [ALL]
    递归成员：引用 cte_name 一次，按迭代逐层扩展
)
SELECT * FROM cte_name;
```

- 必须是 `UNION ALL` 或 `UNION` 连接锚成员与递归成员；`UNION` 会去重并阻断环，代价更高。
- 递归成员中只能引用 CTE 名称一次，且不能出现在子查询、外连接右侧、GROUP BY、窗口函数、LIMIT 中。
- 迭代终止条件：递归成员返回空集，或达到 `cte_max_recursion_depth`（默认 1000）抛错误 3636。
- 递归成员必须为锚成员与递归成员声明兼容的列类型，宽度以较宽者为准。

## 典型用法

| 场景 | 锚成员 | 递归成员 |
|---|---|---|
| 向下查子树 | 指定根节点 | 连接 `parent_id = cte.id` |
| 向上查祖先 | 指定叶子节点 | 连接 `cte.parent_id = t.id` |
| 路径拼接 | `CAST(name AS CHAR(1000))` | `CONCAT(cte.path, '->', t.name)` |
| 层次编号 | `depth = 0` | `cte.depth + 1` |
| 数值序列 | `SELECT 1` | `SELECT n + 1 WHERE n < 10` |

- 路径字符串要显式 `CAST` 出足够长度，否则按锚成员长度截断。
- 存在环状数据时（如 A->B->A）使用 `UNION` 去重，或在路径列上用 `FIND_IN_SET` 过滤已访问节点。

## 递归限制与排错

- `SET SESSION cte_max_recursion_depth = N;` 调整单会话上限；`max_execution_time` 限制执行时长。
- 错误信息 `Recursive query aborted after N iterations` 表示未收敛或层级超过上限，先检查终止条件与连接字段索引。
- 递归成员涉及的 `parent_id`、`id` 列建索引，避免每层全表扫描。
