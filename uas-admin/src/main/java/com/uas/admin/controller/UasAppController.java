package com.uas.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.dev33.satoken.annotation.SaCheckRole;
import com.uas.admin.domain.dto.UasAppDTO;
import com.uas.admin.domain.dto.UasAppQueryDTO;
import com.uas.admin.domain.vo.UasAppCreateVO;
import com.uas.admin.domain.vo.UasAppVO;
import com.uas.admin.service.UasAppService;
import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 第三方应用管理控制器
 */
@Tag(name = "第三方应用管理")
@RestController
@RequestMapping("/api/uas/app")
@RequiredArgsConstructor
public class UasAppController {

    private final UasAppService appService;

    /**
     * 分页查询应用列表
     */
    @Operation(summary = "分页查询应用列表")
    @GetMapping("/list")
    public AjaxResult list(UasAppQueryDTO queryDTO) {
        Page<UasAppVO> page = appService.listPage(queryDTO);
        return AjaxResult.success(page);
    }

    /**
     * 新增应用（自动生成 app_key 和 app_secret）
     */
    @Operation(summary = "新增应用")
    @PostMapping
    public AjaxResult add(@Valid @RequestBody UasAppDTO dto) {
        UasAppCreateVO result = appService.add(dto);
        return AjaxResult.success("新增成功，请妥善保管 App Secret（仅此一次可见）", result);
    }

    /**
     * 修改应用
     */
    @Operation(summary = "修改应用")
    @PutMapping
    public AjaxResult update(@Valid @RequestBody UasAppDTO dto) {
        boolean result = appService.update(dto);
        return result ? AjaxResult.success() : AjaxResult.error("修改应用失败");
    }

    /**
     * 删除应用
     */
    @Operation(summary = "删除应用")
    @DeleteMapping("/{id}")
    public AjaxResult delete(@Parameter(description = "应用ID") @PathVariable Long id) {
        boolean result = appService.delete(id);
        return result ? AjaxResult.success() : AjaxResult.error("删除应用失败");
    }
}
