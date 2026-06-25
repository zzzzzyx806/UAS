package com.uas.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.uas.admin.domain.vo.AccessTokenVO;
import com.uas.admin.service.OAuthService;
import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * OAuth2 授权控制器
 */
@Tag(name = "OAuth2 授权")
@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthService oAuthService;

    @Value("${oauth.frontend-url}")
    private String frontendUrl;

    /**
     * GET /oauth/authorize — 第一步：获取授权码
     *
     * 浏览器直接访问 → 未登录时 302 到前端登录页
     * 前端通过 API 调用（带 Authorization header）→ 返回 JSON
     */
    @Operation(summary = "OAuth2 授权（获取授权码）")
    @GetMapping("/authorize")
    public void authorize(
            @RequestParam String appKey,
            @RequestParam String redirectUri,
            @RequestParam(required = false) String state,
            HttpServletRequest request,
            HttpServletResponse response) throws IOException {

        // 判断是否为 AJAX 请求（通过 X-Requested-With header 区分）
        boolean isAjax = "XMLHttpRequest".equals(request.getHeader("X-Requested-With"));

        // 检查登录状态
        if (!StpUtil.isLogin()) {
            if (isAjax) {
                // API 调用未登录 → 返回 JSON 错误
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"msg\":\"未登录\",\"data\":null}");
                return;
            }
            // 浏览器直接访问 → 重定向到前端登录页
            String callbackUrl = "/oauth/authorize?appKey=" + appKey
                    + "&redirectUri=" + URLEncoder.encode(redirectUri, StandardCharsets.UTF_8);
            if (state != null) {
                callbackUrl += "&state=" + URLEncoder.encode(state, StandardCharsets.UTF_8);
            }
            String loginUrl = frontendUrl + "/#/login?redirect="
                    + URLEncoder.encode(callbackUrl, StandardCharsets.UTF_8);
            response.sendRedirect(loginUrl);
            return;
        }

        // 已登录 → 生成授权码
        try {
            String redirectUrl = oAuthService.authorize(appKey, redirectUri, state);
            if (isAjax) {
                // API 调用 → 返回 JSON
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":200,\"msg\":\"success\",\"data\":{\"redirectUrl\":\""
                        + redirectUrl + "\"}}");
            } else {
                // 浏览器直接访问 → 302 重定向
                response.sendRedirect(redirectUrl);
            }
        } catch (Exception e) {
            if (isAjax) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":400,\"msg\":\"" + e.getMessage() + "\",\"data\":null}");
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            }
        }
    }

    /**
     * POST /oauth/token — 第二步：授权码换 token
     */
    @Operation(summary = "OAuth2 获取 Token（授权码换 token）")
    @PostMapping("/token")
    public AjaxResult token(
            @RequestParam String appKey,
            @RequestParam String appSecret,
            @RequestParam String code,
            @RequestParam(defaultValue = "authorization_code") String grantType) {

        AccessTokenVO tokenVO = oAuthService.token(appKey, appSecret, code, grantType);
        return AjaxResult.success(tokenVO);
    }

    /**
     * GET /oauth/authorize/json — 前端 API 调用入口（自动附加 Authorization header）
     * 前端登录成功后，调用此接口完成授权
     */
    @Operation(summary = "OAuth2 授权（前端 API 调用）")
    @SaCheckLogin
    @GetMapping("/authorize/json")
    public AjaxResult authorizeJson(
            @RequestParam String appKey,
            @RequestParam String redirectUri,
            @RequestParam(required = false) String state) {

        String redirectUrl = oAuthService.authorize(appKey, redirectUri, state);
        return AjaxResult.success(Map.of("redirectUrl", redirectUrl));
    }

    /**
     * GET /oauth/userinfo — 第三方应用通过 access_token 获取用户信息
     */
    @Operation(summary = "OAuth2 获取用户信息（通过 access_token）")
    @GetMapping("/userinfo")
    public AjaxResult userinfo(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return AjaxResult.error(401, "无效的 Authorization header");
        }
        String accessToken = authHeader.substring(7);
        try {
            Map<String, Object> userInfo = oAuthService.getUserInfo(accessToken);
            return AjaxResult.success(userInfo);
        } catch (RuntimeException e) {
            return AjaxResult.error(401, e.getMessage());
        }
    }
}
