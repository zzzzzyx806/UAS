package com.uas.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.uas.auth.domain.entity.LoginLog;
import com.uas.auth.mapper.AuthLoginLogMapper;
import com.uas.auth.service.LoginLogService;
import org.springframework.stereotype.Service;

/**
 * 登录日志 Service 实现类
 */
@Service
public class LoginLogServiceImpl extends ServiceImpl<AuthLoginLogMapper, LoginLog> implements LoginLogService {

    @Override
    public void recordLoginLog(Long userId, String loginType, String ip) {
        LoginLog log = new LoginLog();
        log.setUserId(userId);
        log.setLoginType(loginType);
        log.setIp(ip);
        log.setDeleted(0);
        save(log);
    }
}
