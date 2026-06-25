package com.uas.admin.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * OAuth2 Token 返回 VO
 */
@Data
@AllArgsConstructor
@Schema(description = "OAuth2 Token 返回 VO")
public class AccessTokenVO {

    @Schema(description = "访问令牌")
    private String accessToken;

    @Schema(description = "令牌类型")
    private String tokenType;

    @Schema(description = "过期时间（秒）")
    private Long expiresIn;
}
