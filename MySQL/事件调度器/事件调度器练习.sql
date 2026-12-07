-- 事件调度器练习：开关、创建一次性/周期事件、管理事件
-- dbtest44
USE dbtest44;

-- 1. 查看与开启事件调度器
SHOW VARIABLES LIKE 'event_scheduler';
SET GLOBAL event_scheduler = ON;
SHOW VARIABLES LIKE 'event_scheduler';

CREATE TABLE event_log(
	id INT PRIMARY KEY AUTO_INCREMENT,
	msg VARCHAR(50),
	create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 2. 一次性事件：5 秒后执行
DROP EVENT IF EXISTS e_once;
CREATE EVENT e_once
ON SCHEDULE AT CURRENT_TIMESTAMP + INTERVAL 5 SECOND
DO INSERT INTO event_log(msg) VALUES('一次性事件执行');

-- 3. 周期性事件：每 2 秒执行一次，30 秒后结束
DROP EVENT IF EXISTS e_every;
CREATE EVENT e_every
ON SCHEDULE EVERY 2 SECOND
ENDS CURRENT_TIMESTAMP + INTERVAL 30 SECOND
ON COMPLETION PRESERVE
DO INSERT INTO event_log(msg) VALUES('周期事件执行');

-- 4. 查看事件定义与状态
SHOW EVENTS;
SELECT EVENT_NAME, STATUS, INTERVAL_VALUE, INTERVAL_FIELD, EXECUTE_AT
FROM information_schema.EVENTS WHERE EVENT_SCHEMA = 'dbtest44';

-- 5. 多语句事件：BEGIN...END 包裹（DELIMITER 改分隔符）
DELIMITER //
DROP EVENT IF EXISTS e_multi//
CREATE EVENT e_multi
ON SCHEDULE EVERY 5 SECOND
ENDS CURRENT_TIMESTAMP + INTERVAL 15 SECOND
DO BEGIN
	INSERT INTO event_log(msg) VALUES('多语句-第一条');
	INSERT INTO event_log(msg) VALUES('多语句-第二条');
END//
DELIMITER ;

-- 6. 等待事件执行后查看结果（手动执行下面这句观察）
-- SELECT * FROM event_log ORDER BY id;

-- 7. 暂停 / 恢复 / 修改周期 / 删除
ALTER EVENT e_every DISABLE;
ALTER EVENT e_every ENABLE;
ALTER EVENT e_every ON SCHEDULE EVERY 3 SECOND;
DROP EVENT IF EXISTS e_once;
DROP EVENT IF EXISTS e_every;
DROP EVENT IF EXISTS e_multi;

-- 8. 关闭事件调度器（收尾，避免影响同实例其他库）
SET GLOBAL event_scheduler = OFF;
