package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 资源查询请求DTO
 * 统一的查询入口，支持多种过滤条件、分页和排序
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("资源查询请求")
@Data
public class ResourceQueryRequest {
    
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
     * 排序字段（可选）：resourceName资源名称、fileSize文件大小、createTime创建时间、updateTime最近修改、downloadCount下载次数、viewCount查看次数、auditTime审核时间
     */
    @ApiModelProperty("排序字段（可选）：resourceName资源名称、fileSize文件大小、createTime创建时间、updateTime最近修改、downloadCount下载次数、viewCount查看次数、auditTime审核时间")
    @Size(max = 50, message = "排序字段长度不能超过50个字符")
    private String sortField;
    
    /**
     * 排序方向（可选，默认0）：0=升序ASC，1=降序DESC
     */
    @ApiModelProperty("排序方向（可选，默认0）：0=升序ASC，1=降序DESC")
    private Integer sortOrder;
    
    // ==================== 基础过滤条件 ====================
    
    /**
     * 资源库ID（可选）：不传=查全部资源库的资源
     */
    @ApiModelProperty("资源库ID（可选）：不传=查全部资源库的资源")
    private Long resourceLibraryId;
    
    /**
     * 文件夹ID（可选）：不传=查全部，传入后只查指定文件夹下的资源
     */
    @ApiModelProperty("文件夹ID（可选）：不传=查全部，传入后只查指定文件夹下的资源")
    private Long folderId;
    
    /**
     * 文件类型代码（可选）：pdf、word、excel等
     */
    @ApiModelProperty("文件类型代码（可选）：pdf、word、excel等")
    private List<String> fileType;
    
    /**
     * 关键词搜索（可选）：模糊匹配资源名称
     */
    @ApiModelProperty("关键词搜索（可选）：模糊匹配资源名称")
    @Size(max = 100, message = "关键词长度不能超过100个字符")
    private String keyword;
    
    // ==================== 状态过滤 ====================
    
    /**
     * 审核状态（可选）：不传=查全部，0=待审核，1=审核通过，2=审核拒绝，1,2=已审核（通过或拒绝）。支持逗号分隔的多值
     */
    @ApiModelProperty("审核状态（可选）：不传=查全部，0=待审核，1=审核通过，2=审核拒绝，1,2=已审核（通过或拒绝）。支持逗号分隔的多值")
    private List<String> auditStatus;
    
    /**
     * 是否归档（可选，默认null）：true=只查已归档，false=只查未归档，不传=查全部
     */
    @ApiModelProperty("是否归档（可选，默认null）：true=只查已归档，false=只查未归档，不传=查全部")
    private Boolean archived;
    
    /**
     * 是否只查我创建的（可选，默认false）：true=只查我的，false或不传=查全部
     */
    @ApiModelProperty("是否只查我创建的（可选，默认false）：true=只查我的，false或不传=查全部")
    private Boolean createdByMe;
    
    // ==================== 时间范围过滤 ====================
    
    /**
     * 创建时间-开始（可选）：格式yyyy-MM-dd，查询此日期及之后创建的资源
     */
    @ApiModelProperty("创建时间-开始（可选）：格式yyyy-MM-dd，查询此日期及之后创建的资源")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "创建时间格式必须为yyyy-MM-dd")
    private String createTimeStart;
    
    /**
     * 创建时间-结束（可选）：格式yyyy-MM-dd，查询此日期及之前创建的资源
     */
    @ApiModelProperty("创建时间-结束（可选）：格式yyyy-MM-dd，查询此日期及之前创建的资源")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "创建时间格式必须为yyyy-MM-dd")
    private String createTimeEnd;
    
    public ResourceQueryRequest() {
    }
}

