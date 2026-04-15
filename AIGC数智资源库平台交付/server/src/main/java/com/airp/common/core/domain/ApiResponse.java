package com.airp.common.core.domain;

import lombok.Getter;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ApiResponse
 * 
 * <p>接口通用响应包装，包含状态码、消息、数据、时间戳与请求ID</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Getter
public class ApiResponse<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    /**
     * 响应状态码
     */
    private final int code;
    
    /**
     * 响应消息
     */
    private final String message;
    
    /**
     * 响应数据
     */
    private final T data;
    
    /**
     * 响应时间戳
     */
    private final String timestamp;
    
    /**
     * 请求ID（用于日志追踪）
     */
    private final String requestId;
    
    /**
     * 私有构造函数，使用Builder模式创建对象
     */
    protected ApiResponse(Builder<T> builder) {
        this.code = builder.code;
        this.message = builder.message;
        this.data = builder.data;
        this.timestamp = builder.timestamp != null ? builder.timestamp : LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        this.requestId = builder.requestId;
    }
    
    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return code == ResponseCode.SUCCESS.getCode();
    }
    
    /**
     * 判断是否失败
     */
    public boolean isFailure() {
        return !isSuccess();
    }
    
    /**
     * 成功响应
     */
    public static <T> ApiResponse<T> success(T data) {
        return new Builder<T>()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .data(data)
                .build();
    }
    
    /**
     * 成功响应（自定义消息）
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return new Builder<T>()
                .code(ResponseCode.SUCCESS.getCode())
                .message(message)
                .data(data)
                .build();
    }
    
    /**
     * 成功响应（无数据）
     */
    public static <T> ApiResponse<T> success(String message) {
        return new Builder<T>()
                .code(ResponseCode.SUCCESS.getCode())
                .message(message)
                .data(null)
                .build();
    }
    
    /**
     * 错误响应
     */
    public static <T> ApiResponse<T> error(ResponseCode responseCode) {
        return new Builder<T>()
                .code(responseCode.getCode())
                .message(responseCode.getMessage())
                .data(null)
                .build();
    }
    
    /**
     * 错误响应（自定义消息）
     */
    public static <T> ApiResponse<T> error(ResponseCode responseCode, String message) {
        return new Builder<T>()
                .code(responseCode.getCode())
                .message(message)
                .data(null)
                .build();
    }
    
    /**
     * 错误响应（自定义状态码和消息）
     */
    public static <T> ApiResponse<T> error(int code, String message) {
        return new Builder<T>()
                .code(code)
                .message(message)
                .data(null)
                .build();
    }
    
    /**
     * 创建Builder实例
     */
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }
    
    /**
     * Builder内部类
     */
    public static class Builder<T> {
        private int code;
        private String message;
        private T data;
        private String timestamp;
        private String requestId;
        
        public Builder<T> code(int code) {
            this.code = code;
            return this;
        }
        
        public Builder<T> message(String message) {
            this.message = message;
            return this;
        }
        
        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }
        
        public Builder<T> timestamp(String timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        
        public Builder<T> requestId(String requestId) {
            this.requestId = requestId;
            return this;
        }
        
        public ApiResponse<T> build() {
            return new ApiResponse<>(this);
        }
    }
    
    @Override
    public String toString() {
        return "ApiResponse{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", timestamp='" + timestamp + '\'' +
                ", requestId='" + requestId + '\'' +
                '}';
    }
} 