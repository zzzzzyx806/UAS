package com.uas.admin.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 应用创建响应 VO（仅在创建时返回完整的 app_secret）
 */
@Data
@Schema(description = "应用创建响应 VO")
public class UasAppCreateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "应用名")
    private String appName;

    @Schema(description = "App Key")
    private String appKey;

    @Schema(description = "App Secret（仅创建时返回完整值，请妥善保管）")
    private String appSecret;

    @Schema(description = "回调地址")
    private String callbackUrl;
}
