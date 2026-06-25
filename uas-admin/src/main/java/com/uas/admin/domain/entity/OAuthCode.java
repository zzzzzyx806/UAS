package com.uas.admin.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * OAuth2 授权码实体
 */
@Data
@TableName("oauth_code")
public class OAuthCode {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 授权码
     */
    private String code;

    /**
     * 第三方应用ID
     */
    private Long appId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 回调地址
     */
    private String redirectUri;

    /**
     * 客户端状态参数
     */
    private String state;

    /**
     * 过期时间
     */
    private LocalDateTime expiresAt;

    /**
     * 是否已使用 0-未使用 1-已使用
     */
    private Integer used;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
