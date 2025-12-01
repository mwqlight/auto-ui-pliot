package com.uipilot.exception;

import lombok.Getter;

/**
 * 业务异常类
 * 
 * @author UI Pilot Team
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误信息
     */
    private final String message;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public BusinessException(String message) {
        super(message);
        this.code = 500;
        this.message = message;
    }

    public BusinessException(Integer code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    /**
     * 常用业务异常
     */
    public static BusinessException of(Integer code, String message) {
        return new BusinessException(code, message);
    }

    public static BusinessException of(String message) {
        return new BusinessException(message);
    }

    /**
     * 预定义业务异常
     */
    public static final BusinessException USER_NOT_FOUND = new BusinessException(10001, "用户不存在");
    public static final BusinessException USER_EXISTS = new BusinessException(10002, "用户已存在");
    public static final BusinessException INVALID_CREDENTIALS = new BusinessException(10003, "用户名或密码错误");
    public static final BusinessException TOKEN_EXPIRED = new BusinessException(10004, "Token已过期");
    public static final BusinessException INVALID_TOKEN = new BusinessException(10005, "无效的Token");
    public static final BusinessException PERMISSION_DENIED = new BusinessException(10006, "权限不足");
    public static final BusinessException RESOURCE_NOT_FOUND = new BusinessException(10007, "资源不存在");
    public static final BusinessException OPERATION_FAILED = new BusinessException(10008, "操作失败");
    public static final BusinessException PARAM_ERROR = new BusinessException(10009, "参数错误");
    public static final BusinessException FILE_UPLOAD_FAILED = new BusinessException(10010, "文件上传失败");
    public static final BusinessException AI_SERVICE_ERROR = new BusinessException(10011, "AI服务异常");
    public static final BusinessException COMPONENT_NOT_FOUND = new BusinessException(10012, "组件不存在");
    public static final BusinessException PROJECT_NOT_FOUND = new BusinessException(10013, "项目不存在");

    /**
     * 获取错误码
     */
    public Integer getCode() {
        return code;
    }
}