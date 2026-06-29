package com.uas.admin.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.uas.admin.domain.entity.OperationLog;
import com.uas.admin.service.OperationLogService;
import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 操作日志管理控制器
 */
@Tag(name = "操作日志管理")
@RestController
@RequestMapping("/api/system/operation-log")
@RequiredArgsConstructor
@SaCheckRole("admin")
public class OperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @Operation(summary = "分页查询操作日志")
    @GetMapping("/list")
    public AjaxResult list(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "用户名") @RequestParam(required = false) String username,
            @Parameter(description = "模块") @RequestParam(required = false) String module,
            @Parameter(description = "开始时间") @RequestParam(required = false) String startTime,
            @Parameter(description = "结束时间") @RequestParam(required = false) String endTime) {
        return AjaxResult.success(operationLogService.listPage(pageNum, pageSize, username, module, startTime, endTime));
    }

    /**
     * 获取所有模块（用于筛选下拉框）
     */
    @Operation(summary = "获取所有模块")
    @GetMapping("/modules")
    public AjaxResult getModules() {
        // 返回固定的模块列表
        return AjaxResult.success(List.of("用户管理", "应用管理", "登录日志", "操作日志"));
    }

    /**
     * 根据ID查询操作日志详情
     */
    @Operation(summary = "查询操作日志详情")
    @GetMapping("/{id}")
    public AjaxResult getById(@Parameter(description = "日志ID") @PathVariable Long id) {
        return AjaxResult.success(operationLogService.getById(id));
    }
}
