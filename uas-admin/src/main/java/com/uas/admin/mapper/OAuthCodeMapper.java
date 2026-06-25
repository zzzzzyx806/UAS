package com.uas.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.uas.admin.domain.entity.OAuthCode;
import org.apache.ibatis.annotations.Mapper;

/**
 * OAuth2 授权码 Mapper 接口
 */
@Mapper
public interface OAuthCodeMapper extends BaseMapper<OAuthCode> {
}
