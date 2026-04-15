package com.airp.common.core.domain;

/**
 * ResponseCode
 * 
 * <p>系统标准响应状态码定义，覆盖成功、客户端/业务/系统/第三方异常等</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
public enum ResponseCode {
    
    // 成功状态
    SUCCESS(0, "操作成功"),
    
    // 客户端错误 (1xxx)
    PARAM_ERROR(1001, "参数错误"),
    VALIDATION_ERROR(1002, "数据验证失败"),
    UNAUTHORIZED(1003, "未授权访问"),
    FORBIDDEN(1004, "权限不足"),
    NOT_FOUND(1005, "资源不存在"),
    CONFLICT(1006, "资源冲突"),
    TOO_MANY_REQUESTS(1007, "请求过于频繁"),
    ACCESS_DENIED(1008, "访问被拒绝"),
    
    // 业务错误 (2xxx)
    USER_NOT_EXIST(2001, "用户不存在"),
    USERNAME_EXISTS(2002, "用户名已存在"),
    PASSWORD_ERROR(2003, "密码错误"),
    ACCOUNT_LOCKED(2004, "账户已锁定"),
    TOKEN_EXPIRED(2005, "令牌已过期"),
    SIGNATURE_ERROR(2006, "签名验证失败"),
    BUSINESS_ERROR(2007, "业务处理失败"),
    DATA_REFERENCED(2008, "数据被引用，无法删除"),

    // 系统错误 (5xxx)
    INTERNAL_ERROR(5000, "系统内部错误"),
    SERVICE_UNAVAILABLE(5001, "服务不可用"),
    DATABASE_ERROR(5002, "数据库操作失败"),
    CACHE_ERROR(5003, "缓存操作失败"),
    FILE_UPLOAD_ERROR(5004, "文件上传失败"),
    
    // 第三方服务错误 (6xxx)
    EXTERNAL_SERVICE_ERROR(6001, "外部服务调用失败"),
    API_LIMIT_EXCEEDED(6002, "API调用次数超限");
    
    private final int code;
    private final String message;
    
    ResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public int getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
    
    /**
     * 根据状态码获取枚举
     */
    public static ResponseCode fromCode(int code) {
        for (ResponseCode responseCode : values()) {
            if (responseCode.getCode() == code) {
                return responseCode;
            }
        }
        throw new IllegalArgumentException("Unknown response code: " + code);
    }
} 