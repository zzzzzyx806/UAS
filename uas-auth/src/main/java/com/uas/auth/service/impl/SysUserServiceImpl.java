package com.uas.auth.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.uas.auth.domain.entity.SysUser;
import com.uas.auth.mapper.SysUserMapper;
import com.uas.auth.service.SysUserService;
import org.springframework.stereotype.Service;

/**
 * 用户 Service 实现类
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}