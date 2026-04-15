package com.airp.common.core.domain;

import lombok.Getter;

import java.io.Serializable;

/**
 * ErrorResponse
 * 
 * <p>标准错误响应包装，委托 `ApiResponse<Void>` 并附加字段错误、追踪等细节</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Getter
public class ErrorResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 基础响应对象
     */
    private final ApiResponse<Void> apiResponse;

    /**
     * 错误字段名（用于参数验证错误）
     */
    private final String field;
    
    /**
     * 错误详情
     */
    private final String detail;
    
    /**
     * 错误追踪ID
     */
    private final String traceId;
    
    /**
     * 错误堆栈信息（仅开发环境）
     */
    private final String stackTrace;
    
    /**
     * 私有构造函数，使用Builder模式创建对象
     */
    private ErrorResponse(Builder builder) {
        this.apiResponse = builder.apiResponseBuilder.build();
        this.field = builder.field;
        this.detail = builder.detail;
        this.traceId = builder.traceId;
        this.stackTrace = builder.stackTrace;
    }
    
    // 委托方法到ApiResponse
    public int getCode() { return apiResponse.getCode(); }
    public String getMessage() { return apiResponse.getMessage(); }
    public Void getData() { return apiResponse.getData(); }
    public String getTimestamp() { return apiResponse.getTimestamp(); }
    public String getRequestId() { return apiResponse.getRequestId(); }
    public boolean isSuccess() { return apiResponse.isSuccess(); }
    public boolean isFailure() { return apiResponse.isFailure(); }

    /**
     * 静态工厂方法 - 创建参数错误响应
     */
    public static ErrorResponse paramError(String field, String detail) {
        return new Builder()
                .code(ResponseCode.PARAM_ERROR.getCode())
                .message(ResponseCode.PARAM_ERROR.getMessage())
                .field(field)
                .detail(detail)
                .build();
    }
    
    /**
     * 静态工厂方法 - 创建验证错误响应
     */
    public static ErrorResponse validationError(String field, String detail) {
        return new Builder()
                .code(ResponseCode.VALIDATION_ERROR.getCode())
                .message(ResponseCode.VALIDATION_ERROR.getMessage())
                .field(field)
                .detail(detail)
                .build();
    }
    
    /**
     * 静态工厂方法 - 创建未授权错误响应
     */
    public static ErrorResponse unauthorized(String detail) {
        return new Builder()
                .code(ResponseCode.UNAUTHORIZED.getCode())
                .message(ResponseCode.UNAUTHORIZED.getMessage())
                .detail(detail)
                .build();
    }
    
    /**
     * 静态工厂方法 - 创建权限不足错误响应
     */
    public static ErrorResponse forbidden(String detail) {
        return new Builder()
                .code(ResponseCode.FORBIDDEN.getCode())
                .message(ResponseCode.FORBIDDEN.getMessage())
                .detail(detail)
                .build();
    }
    
    /**
     * 静态工厂方法 - 创建资源不存在错误响应
     */
    public static ErrorResponse notFound(String detail) {
        return new Builder()
                .code(ResponseCode.NOT_FOUND.getCode())
                .message(ResponseCode.NOT_FOUND.getMessage())
                .detail(detail)
                .build();
    }
    
    /**
     * 静态工厂方法 - 创建签名验证错误响应
     */
    public static ErrorResponse signatureError(String detail) {
        return new Builder()
                .code(ResponseCode.SIGNATURE_ERROR.getCode())
                .message(ResponseCode.SIGNATURE_ERROR.getMessage())
                .detail(detail)
                .build();
    }
    
    /**
     * 静态工厂方法 - 创建系统内部错误响应
     */
    public static ErrorResponse internalError(String detail) {
        return new Builder()
                .code(ResponseCode.INTERNAL_ERROR.getCode())
                .message(ResponseCode.INTERNAL_ERROR.getMessage())
                .detail(detail)
                .build();
    }
    
    /**
     * 静态工厂方法 - 创建自定义错误响应
     */
    public static ErrorResponse of(ResponseCode responseCode, String detail) {
        return new Builder()
                .code(responseCode.getCode())
                .message(responseCode.getMessage())
                .detail(detail)
                .build();
    }
    
    /**
     * 创建Builder实例
     */
    public static Builder builder() {
        return new Builder();
    }
    
    /**
     * Builder内部类
     */
    public static class Builder {
        private final ApiResponse.Builder<Void> apiResponseBuilder;
        private String field;
        private String detail;
        private String traceId;
        private String stackTrace;
        
        public Builder() {
            this.apiResponseBuilder = ApiResponse.builder();
        }
        
        public Builder code(int code) {
            this.apiResponseBuilder.code(code);
            return this;
        }
        
        public Builder message(String message) {
            this.apiResponseBuilder.message(message);
            return this;
        }
        
        public Builder data(Void data) {
            this.apiResponseBuilder.data(data);
            return this;
        }
        
        public Builder timestamp(String timestamp) {
            this.apiResponseBuilder.timestamp(timestamp);
            return this;
        }
        
        public Builder requestId(String requestId) {
            this.apiResponseBuilder.requestId(requestId);
            return this;
        }
        
        public Builder field(String field) {
            this.field = field;
            return this;
        }
        
        public Builder detail(String detail) {
            this.detail = detail;
            return this;
        }
        
        public Builder traceId(String traceId) {
            this.traceId = traceId;
            return this;
        }
        
        public Builder stackTrace(String stackTrace) {
            this.stackTrace = stackTrace;
            return this;
        }
        
        public ErrorResponse build() {
            return new ErrorResponse(this);
        }
    }
    
    @Override
    public String toString() {
        return "ErrorResponse{" +
                "apiResponse=" + apiResponse +
                ", field='" + field + '\'' +
                ", detail='" + detail + '\'' +
                ", traceId='" + traceId + '\'' +
                ", stackTrace='" + stackTrace + '\'' +
                '}';
    }
} 