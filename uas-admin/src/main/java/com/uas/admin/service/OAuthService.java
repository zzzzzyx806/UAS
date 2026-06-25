package com.uas.admin.service;

import com.uas.admin.domain.vo.AccessTokenVO;

import java.util.Map;

/**
 * OAuth2 Service 接口
 */
public interface OAuthService {

    /**
     * 生成授权码（需已登录）
     *
     * @param appKey      应用 Key
     * @param redirectUri 回调地址
     * @param state       客户端状态参数
     * @return 完整的回调 URL（含 code 和 state）
     */
    String authorize(String appKey, String redirectUri, String state);

    /**
     * 通过授权码换取 access_token
     *
     * @param appKey     应用 Key
     * @param appSecret  应用 Secret
     * @param code       授权码
     * @param grantType  授权类型（固定 authorization_code）
     * @return Token VO
     */
    AccessTokenVO token(String appKey, String appSecret, String code, String grantType);

    /**
     * 获取 access_token 对应的用户信息
     *
     * @param accessToken access_token
     * @return 用户信息 map（包含 userId, username, nickname, userType）
     */
    Map<String, Object> getUserInfo(String accessToken);
}
