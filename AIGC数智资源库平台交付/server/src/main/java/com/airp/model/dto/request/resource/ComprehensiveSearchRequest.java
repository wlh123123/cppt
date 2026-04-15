package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 综合搜索资源请求DTO
 * 
 * @author airp
 * @version 1.0
 * @since 2025-01-18
 */
@ApiModel("综合搜索资源请求")
@Data
public class ComprehensiveSearchRequest {

    /**
     * 搜索关键词
     */
    @ApiModelProperty("搜索关键词")
    @Size(max = 100, message = "搜索关键词长度不能超过100个字符")
    private String keyword;

    /**
     * 编目ID（用于二次筛选，逗号分隔）
     */
    @ApiModelProperty("编目ID（用于二次筛选，逗号分隔）")
    @Size(max = 500, message = "编目ID长度不能超过500个字符")
    private String catalogIds;

    /**
     * 资源库ID列表（可为空，为空时不限制资源库）
     */
    @ApiModelProperty("资源库ID列表（可为空，为空时不限制资源库）")
    private List<Long> libraryIds;

    /**
     * 标签ID（用于二次筛选，逗号分隔）
     */
    @ApiModelProperty("标签ID（用于二次筛选，逗号分隔）")
    @Size(max = 500, message = "标签ID长度不能超过500个字符")
    private String tagIds;

    /**
     * 页码
     */
    @ApiModelProperty("页码")
    @Min(value = 1, message = "页码必须大于0")
    private Integer page = 1;

    /**
     * 每页数量
     */
    @ApiModelProperty("每页数量")
    @Min(value = 1, message = "每页数量必须大于0")
    @Max(value = 100, message = "每页数量不能超过100")
    private Integer pageSize = 20;

    /**
     * 排序字段
     */
    @ApiModelProperty("排序字段")
    @Size(max = 50, message = "排序字段长度不能超过50个字符")
    private String sortField;

    /**
     * 排序方向：0升序、1降序
     */
    @ApiModelProperty("排序方向：0升序、1降序")
    private Integer sortOrder;

    /**
     * 搜索范围
     */
    @ApiModelProperty("搜索范围")
    @Size(max = 10, message = "搜索范围长度不能超过10个字符")
    private String range;
}


