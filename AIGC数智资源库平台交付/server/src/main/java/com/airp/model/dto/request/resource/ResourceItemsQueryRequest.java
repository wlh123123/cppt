package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 资源项目查询请求DTO（混合列表：文件夹+文件）
 * 用于资源中心主界面的层级浏览
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("资源项目查询请求")
@Data
public class ResourceItemsQueryRequest {
    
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
     * 排序字段（可选）：resourceName资源名称、fileType文件类型、fileSize文件大小、createTime创建时间、updateTime最近修改
     */
    @ApiModelProperty("排序字段（可选）：resourceName资源名称、fileType文件类型、fileSize文件大小、createTime创建时间、updateTime最近修改")
    @Size(max = 50, message = "排序字段长度不能超过50个字符")
    private String sortField;
    
    /**
     * 排序方向（可选，默认0）：0=升序ASC，1=降序DESC
     */
    @ApiModelProperty("排序方向（可选，默认0）：0=升序ASC，1=降序DESC")
    private Integer sortOrder;
    
    // ==================== 过滤条件 ====================
    
    /**
     * 父文件夹ID（可选）：不传表示查询根目录
     */
    @ApiModelProperty("父文件夹ID（可选）：不传表示查询根目录")
    private Long folderId;
    
    /**
     * 关键词搜索（可选）：模糊匹配资源名称或文件夹名称
     */
    @ApiModelProperty("关键词搜索（可选）：模糊匹配资源名称或文件夹名称")
    @Size(max = 100, message = "关键词长度不能超过100个字符")
    private String keyword;
    
    /**
     * 文件类型代码（可选）：pdf、word、excel等，支持fileType=word&fileType=text这种形式
     */
    @ApiModelProperty("文件类型代码（可选）：pdf、word、excel等，支持fileType=word&fileType=text这种形式")
    private List<String> fileType;
    
    /**
     * 项目类型（可选）：folder=只显示文件夹，file=只显示文件，不传=显示全部
     */
    @ApiModelProperty("项目类型（可选）：folder=只显示文件夹，file=只显示文件，不传=显示全部")
    @Size(max = 20, message = "项目类型长度不能超过20个字符")
    private String itemType;
}

