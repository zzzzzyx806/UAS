package com.uas.admin.controller;

import com.uas.common.core.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 */
@Tag(name = "测试接口")
@RestController
public class HelloController {

    /**
     * 测试接口
     */
    @Operation(summary = "测试接口")
    @GetMapping("/hello")
    public AjaxResult hello() {
        return AjaxResult.success("Hello UAS");
    }
}