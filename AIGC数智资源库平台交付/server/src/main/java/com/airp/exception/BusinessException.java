package com.airp.exception;

import com.airp.common.core.domain.ResponseCode;

/**
 * 业务异常类
 * 
 * @author airp
 */
public class BusinessException extends RuntimeException {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 响应状态码
     */
    private final ResponseCode responseCode;
    
    /**
     * 构造函数
     * 
     * @param message 异常消息
     */
    public BusinessException(String message) {
        super(message);
        this.responseCode = ResponseCode.INTERNAL_ERROR;
    }
    
    /**
     * 构造函数
     * 
     * @param responseCode 响应状态码
     * @param message 异常消息
     */
    public BusinessException(ResponseCode responseCode, String message) {
        super(message);
        this.responseCode = responseCode;
    }
    
    /**
     * 构造函数
     * 
     * @param responseCode 响应状态码
     * @param message 异常消息
     * @param cause 原因
     */
    public BusinessException(ResponseCode responseCode, String message, Throwable cause) {
        super(message, cause);
        this.responseCode = responseCode;
    }
    
    /**
     * 获取响应状态码
     * 
     * @return 响应状态码
     */
    public ResponseCode getResponseCode() {
        return responseCode;
    }
    
    /**
     * 创建用户不存在异常
     * 
     * @param message 异常消息
     * @return 业务异常
     */
    public static BusinessException userNotFound(String message) {
        return new BusinessException(ResponseCode.USER_NOT_EXIST, message);
    }
    
    /**
     * 创建权限不足异常
     * 
     * @param message 异常消息
     * @return 业务异常
     */
    public static BusinessException forbidden(String message) {
        return new BusinessException(ResponseCode.FORBIDDEN, message);
    }
    
    /**
     * 创建资源不存在异常
     * 
     * @param message 异常消息
     * @return 业务异常
     */
    public static BusinessException notFound(String message) {
        return new BusinessException(ResponseCode.NOT_FOUND, message);
    }
    
    /**
     * 创建参数错误异常
     * 
     * @param message 异常消息
     * @return 业务异常
     */
    public static BusinessException paramError(String message) {
        return new BusinessException(ResponseCode.PARAM_ERROR, message);
    }
} 