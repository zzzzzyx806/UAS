package com.uas.admin.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户新增/修改 DTO
 */
@Data
@Schema(description = "用户新增/修改 DTO")
public class SystemUserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID（修改时必填）
     */
    @Schema(description = "主键ID（修改时必填）")
    private Long id;

    /**
     * 用户名
     */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度应在3-50个字符之间")
    @Schema(description = "用户名")
    private String username;

    /**
     * 密码（新增时必填）
     */
    @NotBlank(message = "密码不能为空", groups = {Create.class})
    @Size(min = 6, max = 100, message = "密码长度应在6-100个字符之间")
    @Schema(description = "密码")
    private String password;

    /**
     * 昵称
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String phone;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱")
    private String email;

    /**
     * 用户类型 0-管理员 1-普通用户
     */
    @Schema(description = "用户类型 0-管理员 1-普通用户")
    private Integer userType;

    /**
     * 状态 0-禁用 1-正常
     */
    @Schema(description = "状态 0-禁用 1-正常")
    private Integer status;

    /**
     * 创建校验组
     */
    public interface Create {
    }
}