package com.uas.admin.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.uas.admin.domain.dto.LoginLogQueryDTO;
import com.uas.admin.service.LoginLogAdminService;
import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录日志管理控制器
 */
@Tag(name = "登录日志管理")
@RestController
@RequestMapping("/api/system/login-log")
@RequiredArgsConstructor
public class LoginLogController {

    private final LoginLogAdminService loginLogAdminService;

    /**
     * 分页查询登录日志
     */
    @Operation(summary = "分页查询登录日志")
    @GetMapping("/list")
    public AjaxResult list(LoginLogQueryDTO queryDTO) {
        return AjaxResult.success(loginLogAdminService.listPage(queryDTO));
    }
}
