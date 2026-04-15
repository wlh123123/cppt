package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 综合资源搜索请求DTO（支持编目属性）
 * 
 * @author airp
 * @version 1.0
 * @since 2025-10-21
 */
@ApiModel("综合资源搜索请求（支持编目属性）")
@Data
public class CompSearchRequest {

    /**
     * 搜索关键词（字段名：keyword）
     */
    @ApiModelProperty("搜索关键词（字段名：keyword）")
    @Size(max = 100, message = "搜索关键词长度不能超过100个字符")
    private String keyword;

    /**
     * 编目筛选列表（包含编目ID和属性值）
     */
    @ApiModelProperty("编目筛选列表（包含编目ID和属性值）")
    @Valid
    private List<CatalogFilter> catalogs;

    /**
     * 标签ID列表
     */
    @ApiModelProperty("标签ID列表")
    private List<Long> tagIds;

    /**
     * 搜索范围
     */
    @ApiModelProperty("搜索范围")
    @Size(max = 10, message = "搜索范围长度不能超过10个字符")
    private String range = "0";

    /**
     * 资源库ID列表（可为空，为空时不限制资源库）
     */
    @ApiModelProperty("资源库ID列表（可为空，为空时不限制资源库）")
    private List<Long> libraryIds;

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
     * 编目筛选条件内部类
     */
    @ApiModel("编目筛选条件")
    @Data
    public static class CatalogFilter {
        
        /**
         * 编目ID
         */
        @ApiModelProperty("编目ID")
        private Long catalogId;

        /**
         * 编目属性值列表
         */
        @ApiModelProperty("编目属性值列表")
        private List<CatalogAttributeFilter> attributeValues;
    }

    /**
     * 编目属性筛选条件内部类
     */
    @ApiModel("编目属性筛选条件")
    @Data
    public static class CatalogAttributeFilter {
        
        /**
         * 属性ID
         */
        @ApiModelProperty("属性ID")
        private Long attributeId;

        /**
         * 属性值列表
         */
        @ApiModelProperty("属性值列表")
        private List<String> attributeValues;
    }
}

