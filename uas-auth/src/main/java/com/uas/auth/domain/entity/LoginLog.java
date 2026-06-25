package com.uas.auth.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录日志实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("u_login_log")
public class LoginLog extends BaseEntity {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 登录方式（password/sms/enterprise）
     */
    private String loginType;

    /**
     * IP地址
     */
    private String ip;
}
