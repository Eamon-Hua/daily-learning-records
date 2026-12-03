-- JSON 类型练习：创建插入、路径查询、修改函数、生成列索引
-- dbtest40
USE dbtest40;

CREATE TABLE t_json(
	id INT PRIMARY KEY,
	info JSON
);
INSERT INTO t_json VALUES
(1, '{"name": "张三", "age": 25, "skills": ["Java", "MySQL"]}'),
(2, '["a", "b", "c"]'),
(3, '123');

-- 1. 路径查询：-> 与 ->> 的区别
SELECT
	info->'$.name'   AS 带引号,
	info->>'$.name'  AS 去引号,
	info->'$.skills[0]' AS 数组首元素,
	JSON_TYPE(info->'$.age') AS 年龄类型
FROM t_json WHERE id = 1;

-- 2. 路径存在性判断与键列表
SELECT
	JSON_CONTAINS_PATH(info, 'one', '$.age') AS 有age,
	JSON_CONTAINS(info, '"Java"', '$.skills') AS 含Java,
	JSON_KEYS(info) AS 所有键,
	JSON_LENGTH(info) AS 元素个数
FROM t_json WHERE id = 1;

-- 3. 修改：JSON_SET / JSON_INSERT / JSON_REPLACE / JSON_REMOVE
UPDATE t_json SET info = JSON_SET(info, '$.age', 26, '$.city', '南京') WHERE id = 1;
SELECT info->>'$.age' AS 新年龄, info->>'$.city' AS 城市 FROM t_json WHERE id = 1;

UPDATE t_json SET info = JSON_INSERT(info, '$.age', 99) WHERE id = 1;   -- 已存在不改
UPDATE t_json SET info = JSON_REPLACE(info, '$.age', 30) WHERE id = 1;  -- 存在才改
UPDATE t_json SET info = JSON_REMOVE(info, '$.city') WHERE id = 1;
SELECT info FROM t_json WHERE id = 1;

-- 4. 数组追加
UPDATE t_json SET info = JSON_ARRAY_APPEND(info, '$.skills', 'Docker') WHERE id = 1;
SELECT info->'$.skills' AS 技能 FROM t_json WHERE id = 1;

-- 5. 生成列 + 索引：对 JSON 内字段建索引
CREATE TABLE t_user(
	id INT PRIMARY KEY,
	profile JSON,
	user_name VARCHAR(20) GENERATED ALWAYS AS (profile->>'$.name') STORED,
	INDEX idx_user_name (user_name)
);
INSERT INTO t_user(id, profile) VALUES
(1, '{"name": "张三", "age": 25}'),
(2, '{"name": "李四", "age": 30}');
SELECT id, user_name FROM t_user WHERE user_name = '张三';
SHOW INDEX FROM t_user;

-- 6. 非法 JSON 插入会报错（注释保留，执行会中断整份）
-- INSERT INTO t_json VALUES(4, '{bad json}');
