package com.airp.common.core.domain;

import lombok.Getter;
import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * PageResponse
 * 
 * <p>分页响应包装，委托 `ApiResponse<List<T>>` 携带分页数据并扩展分页元信息</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 * @param <T> 分页数据类型
 */
@Getter
public class PageResponse<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 基础响应对象
     */
    private final ApiResponse<List<T>> apiResponse;
    
    /**
     * 总记录数
     */
    private final long total;
    
    /**
     * 当前页码
     */
    private final int pageNum;
    
    /**
     * 每页大小
     */
    private final int pageSize;
    
    /**
     * 总页数
     */
    private final int totalPages;
    
    /**
     * 是否有下一页
     */
    private final boolean hasNext;
    
    /**
     * 是否有上一页
     */
    private final boolean hasPrevious;
    
    /**
     * 私有构造函数，使用Builder模式创建对象
     */
    private PageResponse(Builder<T> builder) {
        this.apiResponse = builder.apiResponseBuilder.build();
        this.total = builder.total;
        this.pageNum = builder.pageNum;
        this.pageSize = builder.pageSize;
        this.totalPages = builder.totalPages;
        this.hasNext = builder.hasNext;
        this.hasPrevious = builder.hasPrevious;
    }
    
    // 委托方法到ApiResponse
    public int getCode() { return apiResponse.getCode(); }
    public String getMessage() { return apiResponse.getMessage(); }
    public List<T> getData() { return apiResponse.getData(); }
    public String getTimestamp() { return apiResponse.getTimestamp(); }
    public String getRequestId() { return apiResponse.getRequestId(); }
    public boolean isSuccess() { return apiResponse.isSuccess(); }
    public boolean isFailure() { return apiResponse.isFailure(); }
    
    /**
     * 静态工厂方法 - 创建分页响应
     */
    public static <T> PageResponse<T> of(List<T> data, long total, int pageNum, int pageSize) {
        int totalPages = (int) Math.ceil((double) total / pageSize);
        boolean hasNext = pageNum < totalPages;
        boolean hasPrevious = pageNum > 1;
        
        return new Builder<T>()
                .code(ResponseCode.SUCCESS.getCode())
                .message(ResponseCode.SUCCESS.getMessage())
                .data(data)
                .total(total)
                .pageNum(pageNum)
                .pageSize(pageSize)
                .totalPages(totalPages)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
    }
    
    /**
     * 创建分页响应（自定义消息）
     */
    public static <T> PageResponse<T> of(List<T> data, long total, int pageNum, int pageSize, String message) {
        int totalPages = (int) Math.ceil((double) total / pageSize);
        boolean hasNext = pageNum < totalPages;
        boolean hasPrevious = pageNum > 1;
        
        return new Builder<T>()
                .code(ResponseCode.SUCCESS.getCode())
                .message(message)
                .data(data)
                .total(total)
                .pageNum(pageNum)
                .pageSize(pageSize)
                .totalPages(totalPages)
                .hasNext(hasNext)
                .hasPrevious(hasPrevious)
                .build();
    }

    /**
     * 创建分页错误响应（自定义消息）
     */
    public static <T> PageResponse<T> error(ResponseCode code, int pageNum, int pageSize) {
        return new Builder<T>()
                .code(code.getCode())
                .message(code.getMessage())
                .data(null)
                .total(0)
                .pageNum(pageNum)
                .pageSize(pageSize)
                .totalPages(0)
                .hasNext(false)
                .hasPrevious(false)
                .build();
    }

    /**
     * 快速创建空的分页对象
     */
    public static <T> PageResponse<T> emptyPage(int pageNum, int pageSize) {
        return of(Collections.emptyList(), 0, pageNum, pageSize);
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
        private ApiResponse.Builder<List<T>> apiResponseBuilder;
        private long total;
        private int pageNum;
        private int pageSize;
        private int totalPages;
        private boolean hasNext;
        private boolean hasPrevious;
        
        public Builder() {
            this.apiResponseBuilder = ApiResponse.builder();
        }
        
        public Builder<T> code(int code) {
            this.apiResponseBuilder.code(code);
            return this;
        }
        
        public Builder<T> message(String message) {
            this.apiResponseBuilder.message(message);
            return this;
        }
        
        public Builder<T> data(List<T> data) {
            this.apiResponseBuilder.data(data);
            return this;
        }
        
        public Builder<T> timestamp(String timestamp) {
            this.apiResponseBuilder.timestamp(timestamp);
            return this;
        }
        
        public Builder<T> requestId(String requestId) {
            this.apiResponseBuilder.requestId(requestId);
            return this;
        }
        
        public Builder<T> total(long total) {
            this.total = total;
            return this;
        }
        
        public Builder<T> pageNum(int pageNum) {
            this.pageNum = pageNum;
            return this;
        }
        
        public Builder<T> pageSize(int pageSize) {
            this.pageSize = pageSize;
            return this;
        }
        
        public Builder<T> totalPages(int totalPages) {
            this.totalPages = totalPages;
            return this;
        }
        
        public Builder<T> hasNext(boolean hasNext) {
            this.hasNext = hasNext;
            return this;
        }
        
        public Builder<T> hasPrevious(boolean hasPrevious) {
            this.hasPrevious = hasPrevious;
            return this;
        }
        
        public PageResponse<T> build() {
            return new PageResponse<>(this);
        }
    }
    
    @Override
    public String toString() {
        return "PageResponse{" +
                "apiResponse=" + apiResponse +
                ", total=" + total +
                ", pageNum=" + pageNum +
                ", pageSize=" + pageSize +
                ", totalPages=" + totalPages +
                ", hasNext=" + hasNext +
                ", hasPrevious=" + hasPrevious +
                '}';
    }
} 