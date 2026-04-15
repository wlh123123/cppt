package com.airp.model.dto.response.resource;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 编目视图对象
 * 
 * @author airp
 */
@ApiModel("编目视图对象")
@Data
public class CatalogVO extends BaseResponseVO {

    /** 编目ID */
    @ApiModelProperty("编目ID")
    private Long catalogId;

    /** 编目名称 */
    @ApiModelProperty("编目名称")
    private String catalogName;

    /** 编目描述 */
    @ApiModelProperty("编目描述")
    private String catalogDescription;

    /** 排序字段 */
    @ApiModelProperty("排序字段")
    private Integer sortOrder;

    /** 状态(0正常 1删除) */
    @ApiModelProperty("状态(0正常 1删除)")
    private String status;

    /** 关联资源数量 */
    @ApiModelProperty("关联资源数量")
    private Long resourceCount;

    /** 是否可删除（没有资源关联时才可删除） */
    @ApiModelProperty("是否可删除（没有资源关联时才可删除）")
    private Boolean deletable;

    /** 编目属性列表 */
    @ApiModelProperty("编目属性列表")
    private List<CatalogAttributeVO> attributes;

    public CatalogVO() {
        this.resourceCount = 0L;
        this.deletable = true;
    }

    /**
     * 设置资源数量（当有资源关联时，不可删除）
     */
    public void setResourceCount(Long resourceCount) {
        this.resourceCount = resourceCount;
        // 当有资源关联时，不可删除
        this.deletable = (resourceCount == null || resourceCount == 0);
    }

    /**
     * 编目属性视图对象
     */
    @ApiModel("编目属性视图对象")
    @Data
    public static class CatalogAttributeVO {

        /** 属性ID */
        @ApiModelProperty("属性ID")
        private Long attributeId;

        /** 属性名称 */
        @ApiModelProperty("属性名称")
        private String attributeName;

        /** 属性类型 */
        @ApiModelProperty("属性类型")
        private String attributeType;

        /** 默认值 */
        @ApiModelProperty("默认值")
        private String defaultValue;

        /** 选项列表 */
        @ApiModelProperty("选项列表")
        private List<OptionVO> options;
    }

    /**
     * 选项视图对象
     */
    @ApiModel("选项视图对象")
    @Data
    public static class OptionVO {

        /** 选项值 */
        @ApiModelProperty("选项值")
        private String value;
    }
}