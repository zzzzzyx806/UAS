package com.uas.admin.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.uas.admin.domain.entity.OAuthCode;
import com.uas.admin.domain.entity.UasApp;
import com.uas.admin.domain.vo.AccessTokenVO;
import com.uas.admin.mapper.OAuthCodeMapper;
import com.uas.admin.mapper.UasAppMapper;
import com.uas.admin.service.OAuthService;
import com.uas.auth.domain.entity.SysUser;
import com.uas.auth.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * OAuth2 Service 实现类
 */
@Service
@RequiredArgsConstructor
public class OAuthServiceImpl implements OAuthService {

    private final UasAppMapper uasAppMapper;
    private final OAuthCodeMapper oAuthCodeMapper;
    private final SysUserMapper sysUserMapper;

    /** 授权码有效期 5 分钟 */
    private static final long CODE_EXPIRE_MINUTES = 5;
    /** access_token 有效期 2 小时 */
    private static final long TOKEN_EXPIRE_SECONDS = 7200;

    /** access_token → userId 映射（生产环境应使用 Redis） */
    private final Map<String, TokenEntry> tokenStore = new ConcurrentHashMap<>();

    @Override
    public String authorize(String appKey, String redirectUri, String state) {
        // 1. 查 appKey → 取 UasApp，校验状态正常
        UasApp app = uasAppMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UasApp>()
                        .eq(UasApp::getAppKey, appKey)
        );
        if (app == null) {
            throw new RuntimeException("应用不存在");
        }
        if (app.getStatus() == null || app.getStatus() != 1) {
            throw new RuntimeException("应用已被禁用");
        }

        // 2. 校验 redirect_uri == callback_url (严格匹配)
        if (!redirectUri.equals(app.getCallbackUrl())) {
            throw new RuntimeException("回调地址不匹配");
        }

        // 3. 检查 Sa-Token 登录状态（由 Controller 层处理，此处不再重复检查）
        long userId = StpUtil.getLoginIdAsLong();

        // 4. 生成随机 code
        String code = UUID.randomUUID().toString().replace("-", "");

        // 5. 存入 OAuthCode 表（5分钟过期）
        OAuthCode oauthCode = new OAuthCode();
        oauthCode.setCode(code);
        oauthCode.setAppId(app.getId());
        oauthCode.setUserId(userId);
        oauthCode.setRedirectUri(redirectUri);
        oauthCode.setState(state);
        oauthCode.setExpiresAt(LocalDateTime.now().plusMinutes(CODE_EXPIRE_MINUTES));
        oauthCode.setUsed(0);
        oauthCode.setCreateTime(LocalDateTime.now());
        oAuthCodeMapper.insert(oauthCode);

        // 6. 返回重定向 URL
        return redirectUri + "?code=" + code + (state != null ? "&state=" + state : "");
    }

    @Override
    public AccessTokenVO token(String appKey, String appSecret, String code, String grantType) {
        // 1. 校验 grant_type
        if (!"authorization_code".equals(grantType)) {
            throw new RuntimeException("不支持的 grant_type，仅支持 authorization_code");
        }

        // 2. 校验 appKey + appSecret 匹配
        UasApp app = uasAppMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<UasApp>()
                        .eq(UasApp::getAppKey, appKey)
                        .eq(UasApp::getAppSecret, appSecret)
        );
        if (app == null) {
            throw new RuntimeException("App Key 或 App Secret 错误");
        }
        if (app.getStatus() == null || app.getStatus() != 1) {
            throw new RuntimeException("应用已被禁用");
        }

        // 3. 查询授权码
        OAuthCode oauthCode = oAuthCodeMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OAuthCode>()
                        .eq(OAuthCode::getCode, code)
        );
        if (oauthCode == null) {
            throw new RuntimeException("授权码不存在");
        }

        // 4. 校验 code 未过期
        if (oauthCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("授权码已过期");
        }

        // 5. 校验 code 未使用
        if (oauthCode.getUsed() != null && oauthCode.getUsed() == 1) {
            throw new RuntimeException("授权码已被使用");
        }

        // 6. 校验 code 对应的 app_id 匹配
        if (!oauthCode.getAppId().equals(app.getId())) {
            throw new RuntimeException("授权码与应用不匹配");
        }

        // 7. 标记 code 已使用（防止重放）
        oauthCode.setUsed(1);
        oAuthCodeMapper.updateById(oauthCode);

        // 8. 生成 access_token (UUID)
        String accessToken = UUID.randomUUID().toString().replace("-", "");

        // 9. 保存 token → userId 映射
        tokenStore.put(accessToken, new TokenEntry(oauthCode.getUserId(),
                LocalDateTime.now().plusSeconds(TOKEN_EXPIRE_SECONDS)));

        // 10. 返回
        return new AccessTokenVO(accessToken, "bearer", TOKEN_EXPIRE_SECONDS);
    }

    @Override
    public Map<String, Object> getUserInfo(String accessToken) {
        TokenEntry entry = tokenStore.get(accessToken);
        if (entry == null) {
            throw new RuntimeException("无效的 access_token");
        }
        if (entry.expiresAt.isBefore(LocalDateTime.now())) {
            tokenStore.remove(accessToken);
            throw new RuntimeException("access_token 已过期");
        }

        SysUser user = sysUserMapper.selectById(entry.userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("userId", user.getId());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());
        result.put("userType", user.getUserType());
        return result;
    }

    /** token 存储条目 */
    private static class TokenEntry {
        final Long userId;
        final LocalDateTime expiresAt;

        TokenEntry(Long userId, LocalDateTime expiresAt) {
            this.userId = userId;
            this.expiresAt = expiresAt;
        }
    }
}
