-- 操作日志表
CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `operation_type` VARCHAR(20) DEFAULT 'OTHER' COMMENT '操作类型（INSERT/UPDATE/DELETE/SELECT/LOGIN/LOGOUT/OTHER）',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块（如：用户管理、应用管理）',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '操作描述',
    `method` VARCHAR(100) DEFAULT NULL COMMENT '请求方法',
    `url` VARCHAR(500) DEFAULT NULL COMMENT '请求URL',
    `params` TEXT DEFAULT NULL COMMENT '请求参数',
    `request_method` VARCHAR(10) DEFAULT NULL COMMENT '请求方式（GET/POST/PUT/DELETE）',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `status` TINYINT DEFAULT 1 COMMENT '操作状态（0-失败 1-成功）',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `duration` BIGINT DEFAULT NULL COMMENT '执行时长（毫秒）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除（0-未删除 1-已删除）',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_module` (`module`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 如果表已存在，添加deleted字段
ALTER TABLE `sys_operation_log` ADD COLUMN IF NOT EXISTS `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除（0-未删除 1-已删除）';
