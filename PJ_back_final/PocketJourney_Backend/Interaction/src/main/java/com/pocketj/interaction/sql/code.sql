-- 创建数据库 PJ
CREATE DATABASE IF NOT EXISTS pj CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库 PJ
USE pj;
-- 删除表（如已存在）
DROP TABLE IF EXISTS `user`;

-- 创建表
CREATE TABLE `user` (
                        `userid` VARCHAR(10) NOT NULL COMMENT '用户ID和账号,例如3332095209，主键',
                        `nickname` VARCHAR(50) NOT NULL COMMENT '用户昵称',
                        `password` VARCHAR(255) NOT NULL COMMENT '密码',
                        `phone` VARCHAR(20) COMMENT '手机号',
                        `sex` VARCHAR(10) COMMENT '性别',
                        `role` VARCHAR(50) COMMENT '身份',
                        `status` TINYINT DEFAULT 1 COMMENT '状态（1表示正常，0表示禁用）',
                        `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        PRIMARY KEY (`userid`),
                        UNIQUE KEY `unique_username` (`nickname`),
                        INDEX `idx_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 创建触发器生成随机的全数字字符串ID
DROP TRIGGER IF EXISTS `before_insert_user`;
DELIMITER //
CREATE TRIGGER `before_insert_user` BEFORE INSERT ON `user`
    FOR EACH ROW
BEGIN
    DECLARE random_id VARCHAR(10);
    -- 生成一个 10 位的随机数字字符串
    SET random_id = LPAD(FLOOR(RAND() * 10000000000), 10, '0');

    -- 确保生成的 ID 在数据库中是唯一的
    WHILE EXISTS (SELECT 1 FROM `user` WHERE `userid` = random_id) DO
            SET random_id = LPAD(FLOOR(RAND() * 10000000000), 10, '0');
        END WHILE;

    -- 设置随机生成的userid
    SET NEW.userid = random_id;
END;
//
DELIMITER ;

INSERT INTO `user` (`nickname`, `password`, `phone`, `sex`, `role`, `status`) VALUES ('JohnDoe', 'password123', '1234567890', 'Male', 'admin', 1);


SELECT * FROM `user`;
