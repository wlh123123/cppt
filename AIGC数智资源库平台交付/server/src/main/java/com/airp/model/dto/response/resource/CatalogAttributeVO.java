package com.airp.model.dto.response.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 编目属性视图对象
 * 
 * @author airp
 */
@ApiModel("编目属性视图对象")
@Data
public class CatalogAttributeVO {

    /** 属性ID */
    @ApiModelProperty("属性ID")
    private Long attributeId;

    /** 编目ID */
    @ApiModelProperty("编目ID")
    private Long catalogId;

    /** 属性名称 */
    @ApiModelProperty("属性名称")
    private String attributeName;

    /** 属性类型(input=文本, radio=单选, checkbox=多选) */
    @ApiModelProperty("属性类型(input=文本, radio=单选, checkbox=多选)")
    private String attributeType;

    /** 属性值(文本类型为字符串, 单选/多选类型为JSON数组) */
    @ApiModelProperty("属性值(文本类型为字符串, 单选/多选类型为JSON数组)")
    private String attributeValue;

    /** 属性颜色(用于前端显示) */
    @ApiModelProperty("属性颜色(用于前端显示)")
    private String attributeColor;

    /** 排序字段 */
    @ApiModelProperty("排序字段")
    private Integer sortOrder;

    /** 创建者 */
    @ApiModelProperty("创建者")
    private String createBy;

    /** 创建时间 */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;

    public CatalogAttributeVO() {
        this.sortOrder = 0;
    }
}