-- 数据库安全练习：最小权限账号、角色、SHOW GRANTS 与触发器审计日志
-- dbtest67
CREATE DATABASE IF NOT EXISTS dbtest67 DEFAULT CHARACTER SET utf8mb4;
USE dbtest67;

CREATE TABLE lab_result (
	id INT PRIMARY KEY AUTO_INCREMENT,
	patient_name VARCHAR(30) NOT NULL,
	item VARCHAR(50) NOT NULL,
	result VARCHAR(50),
	create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 审计日志表：记录敏感表的变更
CREATE TABLE audit_log (
	id BIGINT PRIMARY KEY AUTO_INCREMENT,
	action VARCHAR(10) NOT NULL,
	row_id INT NOT NULL,
	old_value VARCHAR(200),
	new_value VARCHAR(200),
	operator VARCHAR(64) NOT NULL,
	op_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DELIMITER //
CREATE TRIGGER trg_lab_result_insert AFTER INSERT ON lab_result
FOR EACH ROW
BEGIN
	INSERT INTO audit_log(action, row_id, new_value, operator)
	VALUES ('INSERT', NEW.id, CONCAT(NEW.patient_name, '|', NEW.item, '|', NEW.result), CURRENT_USER());
END//

CREATE TRIGGER trg_lab_result_update AFTER UPDATE ON lab_result
FOR EACH ROW
BEGIN
	INSERT INTO audit_log(action, row_id, old_value, new_value, operator)
	VALUES ('UPDATE', NEW.id,
		CONCAT(OLD.patient_name, '|', OLD.result),
		CONCAT(NEW.patient_name, '|', NEW.result), CURRENT_USER());
END//

CREATE TRIGGER trg_lab_result_delete AFTER DELETE ON lab_result
FOR EACH ROW
BEGIN
	INSERT INTO audit_log(action, row_id, old_value, operator)
	VALUES ('DELETE', OLD.id, CONCAT(OLD.patient_name, '|', OLD.result), CURRENT_USER());
END//
DELIMITER ;

-- 1. 预编译参数绑定示例（SQL 预处理语句，参数不参与语法解析）
PREPARE stmt FROM 'SELECT * FROM lab_result WHERE patient_name = ?';
SET @pname = '张三';
EXECUTE stmt USING @pname;
DEALLOCATE PREPARE stmt;

-- 2. 业务写入与审计记录
INSERT INTO lab_result(patient_name,item,result) VALUES
('张三','血常规','正常'),('李四','肝功能','正常');
UPDATE lab_result SET result = '复查' WHERE id = 1;
DELETE FROM lab_result WHERE id = 2;
SELECT * FROM audit_log ORDER BY id;

-- 3. 最小权限账号与角色
CREATE USER 'app_lis'@'localhost' IDENTIFIED BY 'App@2026_Strong';
CREATE ROLE 'r_lis_readwrite';
GRANT SELECT, INSERT, UPDATE ON dbtest67.lab_result TO 'r_lis_readwrite';
GRANT 'r_lis_readwrite' TO 'app_lis'@'localhost';
SHOW GRANTS FOR 'app_lis'@'localhost' USING 'r_lis_readwrite';

-- 4. 回收 UPDATE 权限并查看结果
REVOKE UPDATE ON dbtest67.lab_result FROM 'r_lis_readwrite';
SHOW GRANTS FOR 'app_lis'@'localhost' USING 'r_lis_readwrite';

-- 5. 审计账号与高危权限检查
SELECT user, host, account_locked, password_expired, Grant_priv, Super_priv
FROM mysql.user WHERE user NOT IN ('mysql.infoschema','mysql.session','mysql.sys');

-- 6. 清理测试账号与角色
REVOKE 'r_lis_readwrite' FROM 'app_lis'@'localhost';
DROP USER 'app_lis'@'localhost';
DROP ROLE 'r_lis_readwrite';
