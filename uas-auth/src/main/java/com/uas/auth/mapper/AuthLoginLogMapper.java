package com.uas.auth.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.uas.auth.domain.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 登录日志 Mapper 接口
 */
@Mapper
public interface AuthLoginLogMapper extends BaseMapper<LoginLog> {
}
