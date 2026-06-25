-- 删除旧表
DROP TABLE IF EXISTS `sys_user`;

-- 创建用户表
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `user_type` TINYINT DEFAULT 1 COMMENT '用户类型 0-管理员 1-普通用户',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`),
    KEY `idx_status` (`status`),
    KEY `idx_user_type` (`user_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 插入测试数据
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `phone`, `email`, `user_type`, `status`) VALUES
('admin', '$2a$10$.Lw4GdGDNedagCzupRPpoOOVB53Mn7yuSLYDJbr8WsHOiF6dyEwQa', '系统管理员', '13800138000', 'admin@example.com', 0, 1),
('test', '$2a$10$.Lw4GdGDNedagCzupRPpoOOVB53Mn7yuSLYDJbr8WsHOiF6dyEwQa', '测试用户', '13800138001', 'test@example.com', 1, 1);