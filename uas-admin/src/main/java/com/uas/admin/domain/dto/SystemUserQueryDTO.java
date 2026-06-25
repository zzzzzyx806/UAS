package com.uas.admin.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户查询 DTO
 */
@Data
@Schema(description = "用户查询 DTO")
public class SystemUserQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 页码
     */
    @Schema(description = "页码")
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    @Schema(description = "每页大小")
    private Integer pageSize = 10;

    /**
     * 用户名（模糊查询）
     */
    @Schema(description = "用户名（模糊查询）")
    private String username;

    /**
     * 手机号（模糊查询）
     */
    @Schema(description = "手机号（模糊查询）")
    private String phone;

    /**
     * 状态 0-禁用 1-正常
     */
    @Schema(description = "状态 0-禁用 1-正常")
    private Integer status;
}