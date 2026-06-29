package com.uas.admin.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.uas.admin.domain.dto.SystemUserDTO;
import com.uas.admin.domain.dto.SystemUserQueryDTO;
import com.uas.admin.domain.vo.SystemUserVO;
import com.uas.admin.service.SystemUserService;
import com.uas.admin.annotation.OperLog;
import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 系统用户管理控制器
 */
@Tag(name = "系统用户管理")
@RestController
@RequestMapping("/api/system/user")
@RequiredArgsConstructor
@SaCheckRole("admin")
public class SystemUserController {

    private final SystemUserService userService;

    /**
     * 分页查询用户列表
     */
    @Operation(summary = "分页查询用户列表")
    @GetMapping("/list")
    @OperLog(module = "用户管理", description = "查询用户列表", operationType = "SELECT")
    public AjaxResult list(SystemUserQueryDTO queryDTO) {
        Page<SystemUserVO> page = userService.listPage(queryDTO);
        return AjaxResult.success(page);
    }

    /**
     * 新增用户
     */
    @Operation(summary = "新增用户")
    @PostMapping
    @OperLog(module = "用户管理", description = "新增用户", operationType = "INSERT")
    public AjaxResult add(@Valid @RequestBody SystemUserDTO dto) {
        boolean result = userService.add(dto);
        return result ? AjaxResult.success() : AjaxResult.error("新增用户失败");
    }

    /**
     * 修改用户
     */
    @Operation(summary = "修改用户")
    @PutMapping
    @OperLog(module = "用户管理", description = "修改用户", operationType = "UPDATE")
    public AjaxResult update(@Valid @RequestBody SystemUserDTO dto) {
        boolean result = userService.update(dto);
        return result ? AjaxResult.success() : AjaxResult.error("修改用户失败");
    }

    /**
     * 删除用户（逻辑删除）
     */
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @OperLog(module = "用户管理", description = "删除用户", operationType = "DELETE")
    public AjaxResult delete(@Parameter(description = "用户ID") @PathVariable Long id) {
        boolean result = userService.delete(id);
        return result ? AjaxResult.success() : AjaxResult.error("删除用户失败");
    }
}