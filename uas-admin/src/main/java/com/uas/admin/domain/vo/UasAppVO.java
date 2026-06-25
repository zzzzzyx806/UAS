package com.uas.admin.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 应用 VO（查询列表时使用，secret 脱敏）
 */
@Data
@Schema(description = "应用 VO")
public class UasAppVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "应用名")
    private String appName;

    @Schema(description = "App Key")
    private String appKey;

    @Schema(description = "App Secret（脱敏）")
    private String appSecret;

    @Schema(description = "回调地址")
    private String callbackUrl;

    @Schema(description = "状态 0-禁用 1-正常")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
