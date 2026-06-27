-- ============================================
-- 数据库重建脚本
-- 执行该脚本将重建 uas_system 数据库所有表结构
-- 使用前请确保已创建 uas_system 数据库
-- ============================================

-- 删除旧表（按依赖顺序，先删子表）
DROP TABLE IF EXISTS `oauth2_auth_log`;
DROP TABLE IF EXISTS `sys_role_menu`;
DROP TABLE IF EXISTS `sys_user_role`;
DROP TABLE IF EXISTS `oauth_code`;
DROP TABLE IF EXISTS `sys_login_log`;
DROP TABLE IF EXISTS `u_login_log`;
DROP TABLE IF EXISTS `user_corp`;
DROP TABLE IF EXISTS `user_person`;
DROP TABLE IF EXISTS `sys_menu`;
DROP TABLE IF EXISTS `sys_role`;
DROP TABLE IF EXISTS `sys_user`;
DROP TABLE IF EXISTS `sso_app`;
DROP TABLE IF EXISTS `sys_app`;
DROP TABLE IF EXISTS `uas_app`;

-- ============================================
-- 1. 第三方应用表
-- ============================================
CREATE TABLE `uas_app` (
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

-- ============================================
-- 2. 第三方应用表（OAuth2）
-- ============================================
CREATE TABLE `sys_app` (
  `app_id` bigint NOT NULL AUTO_INCREMENT COMMENT '应用ID',
  `app_name` varchar(100) NOT NULL COMMENT '应用名称',
  `app_key` varchar(64) NOT NULL COMMENT '应用标识',
  `app_secret` varchar(128) NOT NULL COMMENT '应用密钥',
  `redirect_uri` varchar(255) DEFAULT '' COMMENT '回调地址',
  `description` varchar(500) DEFAULT '' COMMENT '应用描述',
  `logo` varchar(255) DEFAULT '' COMMENT '应用图标',
  `status` tinyint DEFAULT '1' COMMENT '状态（0禁用，1启用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除，1已删除）',
  PRIMARY KEY (`app_id`),
  UNIQUE KEY `idx_app_key` (`app_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='第三方应用表（OAuth2）';

-- ============================================
-- 3. SSO 应用表
-- ============================================
CREATE TABLE `sso_app` (
  `app_id` bigint NOT NULL AUTO_INCREMENT COMMENT '应用ID',
  `app_key` varchar(64) NOT NULL COMMENT '应用唯一标识',
  `app_secret` varchar(128) NOT NULL COMMENT '应用密钥',
  `app_name` varchar(100) NOT NULL COMMENT '应用名称',
  `icon` varchar(255) DEFAULT '' COMMENT '应用图标',
  `app_type` varchar(20) DEFAULT 'web' COMMENT '应用类型（web/app/mini）',
  `callback_url` varchar(255) DEFAULT '' COMMENT '回调地址',
  `description` varchar(500) DEFAULT '' COMMENT '应用描述',
  `scope` varchar(255) DEFAULT 'read' COMMENT '权限范围',
  `status` tinyint DEFAULT '1' COMMENT '状态（0禁用，1启用）',
  `create_by` varchar(64) DEFAULT '' COMMENT '创建者',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` varchar(64) DEFAULT '' COMMENT '更新者',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除，1已删除）',
  PRIMARY KEY (`app_id`),
  UNIQUE KEY `idx_app_key` (`app_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SSO 应用表';

-- ============================================
-- 4. 系统用户表
-- ============================================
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

-- ============================================
-- 5. 角色表
-- ============================================
CREATE TABLE `sys_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` varchar(50) NOT NULL COMMENT '角色名称',
  `role_key` varchar(100) NOT NULL COMMENT '权限字符',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态（0禁用，1启用）',
  `remark` varchar(255) DEFAULT '' COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `idx_role_key` (`role_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================
-- 6. 自然人用户表
-- ============================================
CREATE TABLE `user_person` (
  `person_id` bigint NOT NULL AUTO_INCREMENT COMMENT '自然人ID',
  `id_card` varchar(18) DEFAULT '' COMMENT '身份证号',
  `real_name` varchar(50) NOT NULL COMMENT '真实姓名',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `id_type` varchar(20) DEFAULT 'ID_CARD' COMMENT '证件类型',
  `auth_level` tinyint DEFAULT '1' COMMENT '认证等级（1-5级）',
  `avatar` varchar(255) DEFAULT '' COMMENT '头像路径',
  `nick_name` varchar(50) DEFAULT '' COMMENT '昵称',
  `gender` tinyint DEFAULT '0' COMMENT '性别（0未知，1男，2女）',
  `birthday` date DEFAULT NULL COMMENT '出生日期',
  `address` varchar(255) DEFAULT '' COMMENT '地址',
  `status` tinyint DEFAULT '1' COMMENT '状态（0禁用，1启用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT '0' COMMENT '删除标志（0未删除，1已删除）',
  PRIMARY KEY (`person_id`),
  UNIQUE KEY `idx_person_phone` (`phone`),
  UNIQUE KEY `idx_id_card` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='自然人用户表';

-- ============================================
-- 7. 企业用户表
-- ============================================
CREATE TABLE `user_corp` (
  `corp_id` bigint NOT NULL AUTO_INCREMENT COMMENT '企业ID',
  `credit_code` varchar(20) DEFAULT '' COMMENT '统一社会信用代码',
  `corp_name` varchar(100) NOT NULL COMMENT '企业名称',
  `legal_person` varchar(50) DEFAULT '' COMMENT '法定代表人',
  `legal_id_card` varchar(18) DEFAULT '' COMMENT '法人证件号',
  `phone` varchar(20) DEFAULT '' COMMENT '手机号',
  `password` varchar(255) NOT NULL COMMENT '密码',
  `operator_name` varchar(50) DEFAULT '' COMMENT '经办人姓名',
  `operator_id_card` varchar(18) DEFAULT '' COMMENT '经办人证件号',
  `operator_phone` varchar(20) DEFAULT '' COMMENT '经办人手机号',
  `corp_type` varchar(50) DEFAULT '' COMMENT '企业类型',
  `address` varchar(255) DEFAULT '' COMMENT '企业地址',
  `business_scope` varchar(500) DEFAULT '' COMMENT '经营范围',
  `status` tinyint DEFAULT '1' COMMENT '状态（0禁用，1启用）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`corp_id`),
  UNIQUE KEY `idx_credit_code` (`credit_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业用户表';

-- ============================================
-- 8. 菜单表
-- ============================================
CREATE TABLE `sys_menu` (
  `menu_id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint DEFAULT '0' COMMENT '父菜单ID',
  `menu_name` varchar(50) NOT NULL COMMENT '菜单名称',
  `path` varchar(200) DEFAULT '' COMMENT '路由路径',
  `component` varchar(200) DEFAULT '' COMMENT '组件路径',
  `perms` varchar(100) DEFAULT '' COMMENT '权限标识',
  `menu_type` char(1) DEFAULT 'C' COMMENT '类型（M目录，C菜单，F按钮）',
  `icon` varchar(100) DEFAULT '' COMMENT '图标',
  `sort_order` int DEFAULT '0' COMMENT '排序',
  `status` tinyint DEFAULT '1' COMMENT '状态（0禁用，1启用）',
  `is_visible` tinyint DEFAULT '1' COMMENT '是否可见（0隐藏，1显示）',
  `keep_alive` tinyint DEFAULT '0' COMMENT '是否缓存（0否，1是）',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================
-- 9. OAuth2 授权码表
-- ============================================
CREATE TABLE `oauth_code` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `code` VARCHAR(64) NOT NULL COMMENT '授权码',
    `app_id` BIGINT NOT NULL COMMENT '第三方应用ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `redirect_uri` VARCHAR(500) NOT NULL COMMENT '回调地址',
    `state` VARCHAR(255) DEFAULT NULL COMMENT '客户端状态参数',
    `expires_at` DATETIME NOT NULL COMMENT '过期时间',
    `used` TINYINT DEFAULT 0 COMMENT '是否已使用 0-未使用 1-已使用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`),
    KEY `idx_app_id` (`app_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_expires_at` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2 授权码表';

-- ============================================
-- 10. 用户角色关联表
-- ============================================
CREATE TABLE `sys_user_role` (
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`user_id`,`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ============================================
-- 11. 角色菜单关联表
-- ============================================
CREATE TABLE `sys_role_menu` (
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`role_id`,`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- ============================================
-- 12. 登录日志表（U）
-- ============================================
CREATE TABLE `u_login_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `login_type` varchar(20) NOT NULL COMMENT '登录方式（password/sms/enterprise）',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` varchar(50) DEFAULT NULL COMMENT '创建人',
  `update_by` varchar(50) DEFAULT NULL COMMENT '更新人',
  `deleted` tinyint DEFAULT '0' COMMENT '逻辑删除 0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_login_type` (`login_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- ============================================
-- 13. 登录日志表（系统）
-- ============================================
CREATE TABLE `sys_login_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT '0' COMMENT '用户ID',
  `user_name` varchar(50) DEFAULT '' COMMENT '登录用户名',
  `ip_addr` varchar(50) DEFAULT '' COMMENT '登录IP',
  `ip_location` varchar(100) DEFAULT '' COMMENT 'IP归属地',
  `login_type` varchar(20) DEFAULT 'password' COMMENT '登录类型（password/sms/corp）',
  `user_type` varchar(20) DEFAULT 'admin' COMMENT '用户类型（admin/person/corp）',
  `login_result` tinyint DEFAULT '1' COMMENT '登录结果（0失败，1成功）',
  `error_msg` varchar(255) DEFAULT '' COMMENT '错误信息',
  `user_agent` varchar(500) DEFAULT '' COMMENT '浏览器信息',
  `login_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  PRIMARY KEY (`log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- ============================================
-- 14. OAuth2 授权日志表
-- ============================================
CREATE TABLE `oauth2_auth_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `client_id` varchar(64) DEFAULT '' COMMENT '客户端ID',
  `user_id` bigint DEFAULT '0' COMMENT '用户ID',
  `grant_type` varchar(20) DEFAULT '' COMMENT '授权类型',
  `redirect_uri` varchar(255) DEFAULT '' COMMENT '回调地址',
  `scope` varchar(100) DEFAULT '' COMMENT '作用域',
  `code` varchar(100) DEFAULT '' COMMENT '授权码（脱敏）',
  `access_token` varchar(200) DEFAULT '' COMMENT '访问令牌（脱敏）',
  `operation_type` varchar(20) DEFAULT '' COMMENT '操作类型（authorize/token/userinfo）',
  `result` varchar(20) DEFAULT '' COMMENT '操作结果（success/failure）',
  `error_code` varchar(50) DEFAULT '' COMMENT '错误代码',
  `error_description` varchar(255) DEFAULT '' COMMENT '错误描述',
  `client_ip` varchar(50) DEFAULT '' COMMENT '客户端IP',
  `user_agent` varchar(500) DEFAULT '' COMMENT '用户代理',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_client_id` (`client_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='OAuth2授权日志表';

-- ============================================
-- 初始化数据
-- ============================================

-- 插入测试用户（密码为 bcrypt 加密的 "123456"）
INSERT INTO `sys_user` (`username`, `password`, `nickname`, `phone`, `email`, `user_type`, `status`) VALUES
('admin', '$2a$10$.Lw4GdGDNedagCzupRPpoOOVB53Mn7yuSLYDJbr8WsHOiF6dyEwQa', '系统管理员', '13800138000', 'admin@example.com', 0, 1),
('test', '$2a$10$.Lw4GdGDNedagCzupRPpoOOVB53Mn7yuSLYDJbr8WsHOiF6dyEwQa', '测试用户', '13800138001', 'test@example.com', 1, 1);

-- 插入贪吃蛇应用（OAuth2 第三方应用示例）
INSERT INTO `uas_app` (`app_name`, `app_key`, `app_secret`, `callback_url`, `status`, `remark`) VALUES
('贪吃蛇', '1386d349336b419f97eeb6e177325267', 'sk_1c547e8567c74d1b8cef43c43752e710', 'http://localhost:3000/callback', 1, '贪吃蛇小游戏');
