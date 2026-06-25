package com.uas.common.core.domain;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一响应结果
 */
@Data
public class AjaxResult implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 响应消息
     */
    private String message;

    /**
     * 响应数据
     */
    private Object data;

    /**
     * 时间戳
     */
    private Long timestamp;

    public AjaxResult() {
        this.timestamp = System.currentTimeMillis();
    }

    public AjaxResult(Integer code, String message, Object data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应
     */
    public static AjaxResult success() {
        return new AjaxResult(200, "操作成功", null);
    }

    /**
     * 成功响应（带数据）
     */
    public static AjaxResult success(Object data) {
        return new AjaxResult(200, "操作成功", data);
    }

    /**
     * 成功响应（自定义消息）
     */
    public static AjaxResult success(String message, Object data) {
        return new AjaxResult(200, message, data);
    }

    /**
     * 失败响应
     */
    public static AjaxResult error() {
        return new AjaxResult(500, "操作失败", null);
    }

    /**
     * 失败响应（自定义消息）
     */
    public static AjaxResult error(String message) {
        return new AjaxResult(500, message, null);
    }

    /**
     * 失败响应（自定义状态码和消息）
     */
    public static AjaxResult error(Integer code, String message) {
        return new AjaxResult(code, message, null);
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return this.code != null && this.code == 200;
    }
}