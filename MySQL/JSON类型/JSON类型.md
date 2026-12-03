# MySQL JSON 类型

记于 2026.12.01

MySQL 5.7 起支持原生 JSON 数据类型，数据以二进制格式存储，解析时不用转文本，支持按路径查询和修改内部字段。

## 创建与插入

```sql
CREATE TABLE t_json(
	id INT PRIMARY KEY,
	info JSON
);

-- 插入 JSON 对象、数组、标量
INSERT INTO t_json VALUES
(1, '{"name": "张三", "age": 25, "skills": ["Java", "MySQL"]}'),
(2, '["a", "b", "c"]'),
(3, '123');
```

JSON 列自动校验格式，非法文本报 `ERROR 3140 (22032): Invalid JSON text`。JSON 列不能建索引（可给生成列建索引间接实现）。

## 查询函数

```sql
-- 按路径取值（两种写法等价，路径用 $ 表示根）
JSON_EXTRACT(info, '$.name')      -- 结果带双引号："张三"
info->'$.name'                    -- 同上，MySQL 5.7.9+ 的 -> 操作符
info->>'$.name'                   -- 去掉引号，返回纯文本 张三

-- 数组下标从 0 开始
info->'$.skills[0]'               -- "Java"

-- 判断键是否存在
JSON_CONTAINS_PATH(info, 'one', '$.age')   -- 存在任一路径返回 1
JSON_CONTAINS(info, '"Java"', '$.skills')  -- 数组里是否含某值

-- 取所有键
JSON_KEYS(info)                   -- ["name", "age", "skills"]
JSON_LENGTH(info)                 -- 顶层元素个数 3

-- 类型判断
JSON_TYPE(info->'$.age')          -- INTEGER
```

`->` 与 `->>` 的区别：`->` 返回 JSON 值（字符串带引号），`->>` 返回 SQL 值（去引号），做 WHERE 比较时用 `->>`。

## 修改函数

```sql
-- 设置/替换字段（存在则改，不存在则加）
UPDATE t_json SET info = JSON_SET(info, '$.age', 26) WHERE id = 1;
-- JSON_INSERT：只在路径不存在时插入
-- JSON_REPLACE：只在路径存在时替换
-- JSON_REMOVE：删除路径
UPDATE t_json SET info = JSON_REMOVE(info, '$.age') WHERE id = 1;

-- 数组追加
UPDATE t_json SET info = JSON_ARRAY_APPEND(info, '$.skills', 'Docker') WHERE id = 1;
```

## 生成列建立索引

JSON 列本身不能建索引，对经常查询的字段用生成列：

```sql
CREATE TABLE t_user(
	id INT PRIMARY KEY,
	profile JSON,
	user_name VARCHAR(20) GENERATED ALWAYS AS (profile->>'$.name') STORED,
	INDEX idx_user_name (user_name)
);
INSERT INTO t_user(id, profile) VALUES(1, '{"name": "张三", "age": 25}');
SELECT * FROM t_user WHERE user_name = '张三';   -- 走 idx_user_name 索引
```

STORED 生成列物理存储（占空间但查询快），VIRTUAL 不存储（查询时计算，MySQL 5.7 也支持索引 VIRTUAL 列）。

## 与其他类型对比

- JSON vs TEXT：JSON 有格式校验、二进制存储、专用函数，TEXT 只是字符串
- JSON vs 拆列：字段稳定且要频繁查询用普通列 + 索引；字段不固定、结构多变用 JSON
- JSON 适合存配置、扩展属性、标签等半结构化数据

## 完整性与效率

- JSON 文档最大 65535 字节（受 max_allowed_packet 限制）
- null 在 JSON 里是字面量，SQL 的 NULL 是"无值"，`info->'$.x' IS NULL` 与 JSON 里的 null 不同
- JSON 列会占用更多空间，但避免了文本解析开销
