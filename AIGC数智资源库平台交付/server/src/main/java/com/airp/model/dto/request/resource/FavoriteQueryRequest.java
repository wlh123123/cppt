package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

/**
 * 收藏查询请求DTO
 * 支持分页、排序和过滤条件的收藏查询
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("收藏查询请求")
@Data
public class FavoriteQueryRequest {
    
    // ==================== 分页参数 ====================
    
    /**
     * 页码（可选，默认1）：从1开始
     */
    @ApiModelProperty("页码（可选，默认1）：从1开始")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;
    
    /**
     * 每页大小（可选，默认20）：范围1-100
     */
    @ApiModelProperty("每页大小（可选，默认20）：范围1-100")
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    private Integer pageSize = 20;
    
    // ==================== 排序参数 ====================
    
    /**
     * 排序字段（可选）：resourceName资源名称、fileSize文件大小、favoriteTime收藏时间、fileType文件类型
     */
    @ApiModelProperty("排序字段（可选）：resourceName资源名称、fileSize文件大小、favoriteTime收藏时间、fileType文件类型")
    @Size(max = 50, message = "排序字段长度不能超过50个字符")
    private String sortField;
    
    /**
     * 排序方向（可选，默认0）：0=升序ASC，1=降序DESC
     */
    @ApiModelProperty("排序方向（可选，默认0）：0=升序ASC，1=降序DESC")
    private Integer sortOrder;
    
    // ==================== 过滤条件 ====================
    
    /**
     * 资源库ID（可选）：不传=查全部资源库的收藏
     */
    @ApiModelProperty("资源库ID（可选）：不传=查全部资源库的收藏")
    private Long resourceLibraryId;
    
    /**
     * 文件类型代码（可选）：pdf、word、excel等，支持逗号分隔的多值如'word,excel'
     */
    @ApiModelProperty("文件类型代码（可选）：pdf、word、excel等，支持逗号分隔的多值如'word,excel'")
    @Size(max = 50, message = "文件类型长度不能超过50个字符")
    private String fileType;
    
    /**
     * 关键词搜索（可选）：模糊匹配资源名称
     */
    @ApiModelProperty("关键词搜索（可选）：模糊匹配资源名称")
    @Size(max = 100, message = "关键词长度不能超过100个字符")
    private String keyword;
    
    /**
     * 资源类型（可选）：file=文件，folder=文件夹，不传=查全部
     */
    @ApiModelProperty("资源类型（可选）：file=文件，folder=文件夹，不传=查全部")
    @Size(max = 20, message = "资源类型长度不能超过20个字符")
    private String resourceType;
    
    public FavoriteQueryRequest() {
    }
}












