# MySQL EXPLAIN 进阶

记于 2026.12.02

EXPLAIN 显示优化器对 SQL 的执行计划。type、key、rows 是基本项，key_len、ref、filtered、Extra 提供索引使用细节和过滤过程的更多信息。

## 输出字段全览

```sql
EXPLAIN SELECT ...;
```

id / select_type / table / partitions / type / possible_keys / key / key_len / ref / rows / filtered / Extra

## key_len：实际使用的索引长度

- 表示索引中使用的字节数，可判断**联合索引实际用到了几列**
- 计算规则：定长字段按类型长度，变长字段（VARCHAR）额外 +2 字节；允许 NULL 再 +1 字节
  - INT 4，BIGINT 8，DATETIME 8（5.6+），CHAR(n) = n×字符集字节数，VARCHAR(n) = n×字符集字节数 + 2
  - utf8mb4 每字符 4 字节
- 示例：联合索引 (a INT, b VARCHAR(10)) 用 utf8mb4，只用到 a 时 key_len = 4；a、b 都用到时 key_len = 4 + (10×4+2) = 46

key_len 只看用了几列，**不看用得好不好**（是不是等值匹配要看 ref/type）。

## ref：索引匹配的参照对象

- 常数：const（等值匹配常量）
- 字段名：库名.表名.字段名（join 时前表的某个字段）
- func：匹配的是函数结果
- NULL：没用索引或索引列值为 NULL

type = ref 时，ref 列显示用哪个值去索引里查。例如 `WHERE a = 5`，ref = const；`t1 JOIN t2 ON t1.a = t2.a`，t2 的 ref = db.t1.a。

## filtered：过滤比例

- 表示存储引擎返回的行里，还有多少百分比会被 WHERE 条件过滤留下
- 100 表示全部留下，数值越低说明过滤越晚、越浪费
- 与 rows 相乘得到预估最终行数：rows × filtered%

```sql
-- rows=1000 filtered=10.00 → 预估 100 行通过 WHERE 过滤
```

filtered 是优化器**估算值**，依据统计信息，不总是准。filtered 很低但 possible_keys 没有合适的索引，通常是补索引的信号。

## Extra：附加信息

常见值：

| Extra | 含义 | 处理方向 |
| :--- | :--- | :--- |
| Using index | 覆盖索引，不用回表 | 好 |
| Using where | 存储引擎返回后 Server 层还要过滤 | 看 filtered 和索引 |
| Using index condition | ICP，索引条件下推，部分条件在引擎层过滤 | 可接受 |
| Using temporary | 用了临时表（GROUP BY / DISTINCT / 排序） | 优化 GROUP BY / ORDER BY |
| Using filesort | 额外排序，无法用索引完成 | 给排序字段建索引 |
| Using join buffer | join 没走索引，用缓存块嵌套循环 | 给被驱动表 join 字段建索引 |
| Select tables optimized away | 聚合函数用索引直接得到结果 | 优 |
| Impossible WHERE | WHERE 恒假，不执行 | 优 |
| Range checked for each record | 没有合适索引，逐行检查 | 建索引 |

## ICP（Index Condition Pushdown）

MySQL 5.6+ 的优化：把 WHERE 条件下推到存储引擎，在索引扫描阶段就过滤掉不满足条件的记录，减少回表次数。Extra 显示 Using index condition。

```sql
-- 联合索引 (a, b)，WHERE a = 1 AND b LIKE '%x'
-- 没有 ICP：引擎返回所有 a=1 的行，Server 层用 b LIKE 过滤
-- 有 ICP：引擎在索引里就用 b LIKE 过滤，只回表命中的行
```

## 实战分析顺序

1. type：至少到 range，ALL 要优化
2. key：是否用上预期索引（possible_keys 有但 key 为 NULL → 索引失效）
3. key_len：联合索引用了几列
4. rows：扫描行数估算
5. filtered：过滤效率
6. Extra：出现 Using filesort / Using temporary 重点看
