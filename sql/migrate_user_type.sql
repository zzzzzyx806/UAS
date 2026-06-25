-- 为现有 sys_user 表添加 user_type 字段（如已存在则忽略）
ALTER TABLE `sys_user`
    ADD COLUMN `user_type` TINYINT DEFAULT 1 COMMENT '用户类型 0-管理员 1-普通用户' AFTER `email`,
    ADD KEY `idx_user_type` (`user_type`);

-- 更新已有管理员账号（admin）为管理员类型
UPDATE `sys_user` SET `user_type` = 0 WHERE `username` = 'admin';

-- 更新已有普通用户为普通用户类型
UPDATE `sys_user` SET `user_type` = 1 WHERE `user_type` IS NULL;
