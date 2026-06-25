-- 修复已有数据中 create_time 和 update_time 为 NULL 的记录
UPDATE sys_user SET create_time = NOW(), update_time = NOW() WHERE create_time IS NULL;