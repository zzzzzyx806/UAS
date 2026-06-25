package com.uas.admin.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 登录日志 VO
 */
@Data
@Schema(description = "登录日志 VO")
public class LoginLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "登录方式（password/sms/enterprise）")
    private String loginType;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "登录时间")
    private LocalDateTime createTime;
}
