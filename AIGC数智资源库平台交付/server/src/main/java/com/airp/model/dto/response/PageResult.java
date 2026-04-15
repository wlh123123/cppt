package com.airp.model.dto.response;

import java.util.List;
import java.util.Map;

/**
 * 统一分页响应DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
public class PageResult<T> {
    // 数据列表
    private List<T> items;
    // 当前页（从1开始）
    private Integer page;
    // 每页大小
    private Integer pageSize;
    // 总记录数
    private Long total;
    // 总页数
    private Integer totalPages;
    // 扩展数据（如标签树等）
    private Map<String, Object> extData;
    
    public PageResult() {
    }
    
    public PageResult(List<T> items, Integer page, Integer pageSize, Long total) {
        this.items = items;
        this.page = page;
        this.pageSize = pageSize;
        this.total = total;
        this.totalPages = (int) Math.ceil((double) total / pageSize);
    }
    
    // 静态工厂方法
    public static <T> PageResult<T> of(List<T> items, Integer page, Integer pageSize, Long total) {
        return new PageResult<>(items, page, pageSize, total);
    }
    
    // Getters and Setters
    public List<T> getItems() {
        return items;
    }
    
    public void setItems(List<T> items) {
        this.items = items;
    }
    
    public Integer getPage() {
        return page;
    }
    
    public void setPage(Integer page) {
        this.page = page;
    }
    
    public Integer getPageSize() {
        return pageSize;
    }
    
    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }
    
    public Long getTotal() {
        return total;
    }
    
    public void setTotal(Long total) {
        this.total = total;
    }
    
    public Integer getTotalPages() {
        return totalPages;
    }
    
    public void setTotalPages(Integer totalPages) {
        this.totalPages = totalPages;
    }
    
    public Map<String, Object> getExtData() {
        return extData;
    }
    
    public void setExtData(Map<String, Object> extData) {
        this.extData = extData;
    }
    
    @Override
    public String toString() {
        return "PageResult{" +
                "items=" + items +
                ", page=" + page +
                ", pageSize=" + pageSize +
                ", total=" + total +
                ", totalPages=" + totalPages +
                ", extData=" + extData +
                '}';
    }
}







