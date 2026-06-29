package com.uas.admin.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.uas.admin.service.SystemUserService;
import com.uas.auth.domain.entity.SysUser;
import com.uas.auth.service.LoginLogService;
import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录控制器
 */
@Tag(name = "登录管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class LoginController {

    private final SystemUserService userService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final LoginLogService loginLogService;

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    /**
     * 登录接口
     */
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public AjaxResult login(@RequestParam String username, @RequestParam String password, HttpServletRequest request) {
        SysUser user = userService.lambdaQuery()
                .eq(SysUser::getUsername, username)
                .one();

        if (user == null) {
            return AjaxResult.error(401, "用户名或密码错误");
        }

        if (user.getStatus() == null || user.getStatus() == 0) {
            return AjaxResult.error(401, "账号已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            return AjaxResult.error(401, "用户名或密码错误");
        }

        // 获取客户端IP并记录登录日志
        String clientIp = getClientIp(request);
        loginLogService.recordLoginLog(user.getId(), "password", clientIp);

        StpUtil.login(user.getId());
        StpUtil.getSession().set("userType", user.getUserType());
        StpUtil.getSession().set("username", user.getUsername());
        StpUtil.getSession().set("nickname", user.getNickname());

        Map<String, Object> result = new HashMap<>();
        result.put("token", StpUtil.getTokenValue());
        result.put("userType", user.getUserType());
        result.put("username", user.getUsername());
        result.put("nickname", user.getNickname());

        return AjaxResult.success(result);
    }

    @Operation(summary = "获取当前用户信息")
    @SaCheckLogin
    @GetMapping("/me")
    public AjaxResult me() {
        Map<String, Object> result = new HashMap<>();
        result.put("userId", StpUtil.getLoginIdAsLong());
        result.put("userType", StpUtil.getSession().get("userType"));
        result.put("username", StpUtil.getSession().get("username"));
        result.put("nickname", StpUtil.getSession().get("nickname"));
        return AjaxResult.success(result);
    }

    @Operation(summary = "用户登出")
    @SaCheckLogin
    @PostMapping("/logout")
    public AjaxResult logout() {
        StpUtil.logout();
        return AjaxResult.success("登出成功");
    }

    @Operation(summary = "生成 BCrypt 密码")
    @GetMapping("/bcrypt")
    public AjaxResult bcrypt(@RequestParam String password) {
        return AjaxResult.success(passwordEncoder.encode(password));
    }
}
