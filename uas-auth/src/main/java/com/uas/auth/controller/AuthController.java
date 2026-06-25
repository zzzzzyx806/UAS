package com.uas.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
public class AuthController {

    /**
     * 需要登录的测试接口
     */
    @Operation(summary = "需要登录的测试接口")
    @SaCheckLogin
    @GetMapping("/test")
    public AjaxResult test() {
        return AjaxResult.success("认证测试成功");
    }
}
