package com.uas.admin.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 应用查询 DTO
 */
@Data
@Schema(description = "应用查询 DTO")
public class UasAppQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "页码")
    private Integer pageNum = 1;

    @Schema(description = "每页大小")
    private Integer pageSize = 10;

    @Schema(description = "应用名（模糊查询）")
    private String appName;

    @Schema(description = "状态 0-禁用 1-正常")
    private Integer status;
}
