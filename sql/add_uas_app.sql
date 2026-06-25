-- 创建第三方应用表
CREATE TABLE IF NOT EXISTS `uas_app` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `app_name` VARCHAR(100) NOT NULL COMMENT '应用名',
    `app_key` VARCHAR(64) NOT NULL COMMENT 'App Key',
    `app_secret` VARCHAR(128) NOT NULL COMMENT 'App Secret',
    `callback_url` VARCHAR(500) DEFAULT NULL COMMENT '回调地址',
    `status` TINYINT DEFAULT 1 COMMENT '状态 0-禁用 1-正常',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` VARCHAR(50) DEFAULT NULL COMMENT '创建人',
    `update_by` VARCHAR(50) DEFAULT NULL COMMENT '更新人',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除 0-未删除 1-已删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_app_key` (`app_key`),
    UNIQUE KEY `uk_app_name` (`app_name`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方应用表';
