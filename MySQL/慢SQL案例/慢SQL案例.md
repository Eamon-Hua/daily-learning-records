# MySQL 慢 SQL 案例：索引失效排查实战

记于 2026.12.11

用一组具体案例复现索引失效，结合 EXPLAIN 看 type/key/Extra 的变化，归纳排查方法。索引本身见「索引概述/索引操作」，这里聚焦"为什么没走索引"。

## 排查流程

1. 开启慢查询日志定位慢 SQL：`slow_query_log=ON`、`long_query_time=1`，用 `mysqldumpslow`/`pt-query-digest` 汇总。
2. `EXPLAIN` 看执行计划：重点 type（ALL 最差）、key（NULL=没走索引）、rows（扫描行数）、Extra（Using filesort/temporary）。
3. 对照索引失效场景逐项排查。
4. 建/调索引后再次 EXPLAIN 对比 rows 和 type。

## 索引失效经典场景

假设 `emp(id 主键, name, age, dept, phone, create_time)`，建了 `INDEX idx_dept_age(dept,age)`、`INDEX idx_phone(phone)`、`INDEX idx_create(create_time)`。

**1. 违反最左前缀**

```sql
-- 用不上 idx_dept_age（跳过首列 dept）
EXPLAIN SELECT * FROM emp WHERE age = 25;
-- 能用：WHERE dept='技术部' 或 WHERE dept='技术部' AND age=25
```

**2. 对索引列做函数/运算/隐式转换**

```sql
-- 失效：列上套函数
EXPLAIN SELECT * FROM emp WHERE YEAR(create_time) = 2026;
-- 优化：改写成范围
EXPLAIN SELECT * FROM emp WHERE create_time >= '2026-01-01' AND create_time < '2027-01-01';

-- 失效：隐式转换（phone 是 varchar，传数字）
EXPLAIN SELECT * FROM emp WHERE phone = 13800138000;
-- 优化：传字符串
EXPLAIN SELECT * FROM emp WHERE phone = '13800138000';

-- 失效：列上做运算
EXPLAIN SELECT * FROM emp WHERE age + 1 = 26;
```

**3. LIKE 前缀通配**

```sql
EXPLAIN SELECT * FROM emp WHERE name LIKE '%三';    -- 失效，左边不确定
EXPLAIN SELECT * FROM emp WHERE name LIKE '张%';    -- 可用（需 name 上有索引）
```

**4. OR 连接未索引列**

```sql
-- phone 有索引、name 没索引 → 整个 OR 用不上索引
EXPLAIN SELECT * FROM emp WHERE phone = '13800138000' OR name = '张三';
```

**5. 优化器判断全表更快**

小表、或查询返回大部分行时，优化器可能放弃索引直接全表扫（走索引反而要大量回表）。这时 EXPLAIN 显示 ALL 但不一定是问题。用 `FORCE INDEX(idx_phone)` 可强制验证，但通常让优化器自己判断。

**6. 联合索引范围列后的列用不上**

```sql
-- idx_dept_age(dept,age)：dept 是范围，age 用不上索引
EXPLAIN SELECT * FROM emp WHERE dept > '技术部' AND age = 25;
-- 等值+范围组合才能让后续列用上
EXPLAIN SELECT * FROM emp WHERE dept = '技术部' AND age > 25;
```

## 案例：一个真实慢查询优化

```sql
-- 原始：按日期+部门查，对日期套函数 + 选全部列
SELECT * FROM emp WHERE YEAR(create_time)=2026 AND dept='技术部' ORDER BY age;
-- 问题：YEAR() 使 create_time 索引失效；dept 过滤后 ORDER BY age 触发 filesort

-- 优化后：
-- 1) 日期改范围  2) 建联合索引 (dept, create_time, age) 覆盖过滤+排序
CREATE INDEX idx_dept_time_age ON emp(dept, create_time, age);
SELECT * FROM emp
WHERE dept='技术部' AND create_time >= '2026-01-01' AND create_time < '2027-01-01'
ORDER BY age;
-- EXPLAIN: Extra 不再出现 Using filesort（数据量大时优化器倾向选覆盖过滤+排序的联合索引）
```

## 排查口诀

索引列保持"干净"：不套函数、不做运算、不做隐式转换、LIKE 不以前缀通配；联合索引遵守最左前缀、范围列放最后；查询列尽量被索引覆盖；OR 两边都要有索引。最后始终用 EXPLAIN 验证，不要凭感觉。
