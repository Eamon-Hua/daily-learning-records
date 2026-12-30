-- 全文索引与空间索引练习：ngram 中文全文检索与 SPATIAL 范围查询
-- dbtest81
CREATE DATABASE IF NOT EXISTS dbtest81 DEFAULT CHARACTER SET utf8mb4;
USE dbtest81;

CREATE TABLE ft_article (
	id INT PRIMARY KEY AUTO_INCREMENT,
	title VARCHAR(100) NOT NULL,
	content TEXT,
	FULLTEXT KEY ft_title_content (title, content) WITH PARSER ngram
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO ft_article(title,content) VALUES
('MySQL 索引优化', '联合索引遵循最左前缀原则，覆盖索引可以避免回表'),
('Java 并发编程', '线程池与锁机制保证多线程环境下的数据一致性'),
('MySQL 事务与锁', 'InnoDB 使用 MVCC 与临键锁处理并发读写与幻读');

-- 1. 自然语言模式：按相关性得分排序
SELECT id, title, ROUND(MATCH(title,content) AGAINST('索引' IN NATURAL LANGUAGE MODE), 4) AS score
FROM ft_article
WHERE MATCH(title,content) AGAINST('索引' IN NATURAL LANGUAGE MODE) ORDER BY score DESC;

-- 2. 布尔模式：必须包含与排除
SELECT id, title FROM ft_article
WHERE MATCH(title,content) AGAINST('+MySQL -Java' IN BOOLEAN MODE);

CREATE TABLE geo_place (
	id INT PRIMARY KEY AUTO_INCREMENT,
	name VARCHAR(50) NOT NULL,
	loc POINT NOT NULL SRID 0,
	SPATIAL KEY sp_loc (loc)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO geo_place(name,loc) VALUES
('南京鼓楼', ST_GeomFromText('POINT(118.78 32.06)', 0)),
('南京玄武', ST_GeomFromText('POINT(118.80 32.04)', 0)),
('徐州云龙', ST_GeomFromText('POINT(117.20 34.25)', 0));

-- 3. MBR 外接矩形范围筛选（可命中空间索引）
SELECT id, name, ST_AsText(loc) AS location FROM geo_place
WHERE MBRContains(ST_GeomFromText('POLYGON((118.70 31.95,118.90 31.95,118.90 32.15,118.70 32.15,118.70 31.95))', 0), loc);

-- 4. ST_ 精确距离计算与排序
SELECT id, name, ROUND(ST_Distance(loc, ST_GeomFromText('POINT(118.78 32.06)', 0)), 5) AS dist
FROM geo_place ORDER BY dist;

-- 5. 查看索引类型确认 FULLTEXT 与 SPATIAL 已建立
SELECT TABLE_NAME, INDEX_NAME, INDEX_TYPE FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'dbtest81' GROUP BY TABLE_NAME, INDEX_NAME, INDEX_TYPE;
