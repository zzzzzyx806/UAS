package com.uas.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.uas.auth.domain.entity.LoginLog;

/**
 * 登录日志 Service 接口
 */
public interface LoginLogService extends IService<LoginLog> {

    /**
     * 记录登录日志
     *
     * @param userId    用户ID
     * @param loginType 登录方式（password/sms/enterprise）
     * @param ip        IP地址
     */
    void recordLoginLog(Long userId, String loginType, String ip);
}
