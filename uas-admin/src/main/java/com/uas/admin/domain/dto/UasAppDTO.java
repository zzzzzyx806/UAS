package com.uas.admin.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 应用新增/修改 DTO
 */
@Data
@Schema(description = "应用新增/修改 DTO")
public class UasAppDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID（修改时必填）")
    private Long id;

    @NotBlank(message = "应用名不能为空")
    @Schema(description = "应用名")
    private String appName;

    @Schema(description = "回调地址")
    private String callbackUrl;

    @Schema(description = "状态 0-禁用 1-正常")
    private Integer status;

    @Schema(description = "备注")
    private String remark;
}
