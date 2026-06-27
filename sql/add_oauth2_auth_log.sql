-- 创建 OAuth2 授权日志表
CREATE TABLE IF NOT EXISTS `oauth2_auth_log` (
  `log_id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `client_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '客户端ID',
  `user_id` bigint DEFAULT '0' COMMENT '用户ID',
  `grant_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '授权类型',
  `redirect_uri` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '回调地址',
  `scope` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '作用域',
  `code` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '授权码（脱敏）',
  `access_token` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '访问令牌（脱敏）',
  `operation_type` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '操作类型（authorize/token/userinfo）',
  `result` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '操作结果（success/failure）',
  `error_code` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '错误代码',
  `error_description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '错误描述',
  `client_ip` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '客户端IP',
  `user_agent` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '用户代理',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`log_id`),
  KEY `idx_client_id` (`client_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OAuth2授权日志表';
