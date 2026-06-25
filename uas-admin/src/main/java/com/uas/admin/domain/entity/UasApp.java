package com.uas.admin.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.uas.auth.domain.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 第三方应用实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("uas_app")
public class UasApp extends BaseEntity {

    /**
     * 应用名
     */
    private String appName;

    /**
     * App Key
     */
    private String appKey;

    /**
     * App Secret
     */
    private String appSecret;

    /**
     * 回调地址
     */
    private String callbackUrl;

    /**
     * 状态 0-禁用 1-正常
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
