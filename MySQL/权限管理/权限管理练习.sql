-- 权限管理练习：建用户、授权、回收、查看，角色演示
-- dbtest37
USE dbtest37;

-- 1. 建表与数据
CREATE TABLE emp(
	id INT PRIMARY KEY AUTO_INCREMENT,
	ename VARCHAR(15) NOT NULL,
	salary DOUBLE(10,2)
);
INSERT INTO emp(ename, salary) VALUES('张三', 5000),('李四', 8000);

-- 2. 创建用户（8.0 语法，授权分离）
DROP USER IF EXISTS 'app'@'%';
DROP USER IF EXISTS 'boss'@'%';
CREATE USER 'app'@'%' IDENTIFIED BY 'App@123456';
CREATE USER 'boss'@'%' IDENTIFIED BY 'Boss@123456';

-- 3. 查看用户与主机
SELECT user, host FROM mysql.user WHERE user IN ('app', 'boss');

-- 4. 授权：库级 DML
GRANT SELECT, INSERT, UPDATE ON dbtest37.emp TO 'app'@'%';
GRANT ALL PRIVILEGES ON dbtest37.* TO 'boss'@'%';

-- 5. 查看授权结果
SHOW GRANTS FOR 'app'@'%';
SHOW GRANTS FOR 'boss'@'%';

-- 6. 回收一个权限
REVOKE INSERT ON dbtest37.emp FROM 'app'@'%';
SHOW GRANTS FOR 'app'@'%';

-- 7. 列级授权：只许看姓名不许看工资
GRANT SELECT (id, ename) ON dbtest37.emp TO 'app'@'%';
SHOW GRANTS FOR 'app'@'%';

-- 8. 转授权开关
GRANT SELECT ON dbtest37.emp TO 'boss'@'%' WITH GRANT OPTION;
SHOW GRANTS FOR 'boss'@'%';

-- 9. 修改密码与重命名
ALTER USER 'app'@'%' IDENTIFIED BY 'App@654321';
RENAME USER 'boss'@'%' TO 'chief'@'%';

-- 10. 角色（8.0）
DROP ROLE IF EXISTS 'r_read';
CREATE ROLE 'r_read';
GRANT SELECT ON dbtest37.* TO 'r_read';
GRANT 'r_read' TO 'app'@'%';
SELECT CURRENT_USER();
SHOW GRANTS FOR 'app'@'%' USING 'r_read';

-- 11. 清理
DROP USER IF EXISTS 'app'@'%';
DROP USER IF EXISTS 'chief'@'%';
DROP ROLE IF EXISTS 'r_read';
