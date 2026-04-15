package com.airp.model.dto.response.resource;

import com.airp.common.utils.AttributeValueUtils;
import com.airp.model.dto.response.common.BaseResponseVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 资源编目关联信息VO
 * 支持动态编目属性值的显示
 * 
 * @author airp
 */
@ApiModel("资源编目关联信息VO")
@Data
public class ResourceCatalogVO extends BaseResponseVO {

    /** 关联ID */
    @ApiModelProperty("关联ID")
    private Long relationId;

    /** 资源ID */
    @ApiModelProperty("资源ID")
    private Long resourceId;

    /** 编目ID */
    @ApiModelProperty("编目ID")
    private Long catalogId;

    /** 编目名称 */
    @ApiModelProperty("编目名称")
    private String catalogName;

    /** 编目路径 */
    @ApiModelProperty("编目路径")
    private String catalogPath;

    /** 关联时间 */
    @ApiModelProperty("关联时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date relationTime;

    /** 状态(0正常 1删除) */
    @ApiModelProperty("状态(0正常 1删除)")
    private String status;

    /** 状态描述 */
    @ApiModelProperty("状态描述")
    private String statusDesc;

    /** 编目属性值列表 */
    @ApiModelProperty("编目属性值列表")
    private List<CatalogAttributeValueVO> attributeValues;

    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;

    public ResourceCatalogVO() {
    }

    /**
     * 设置状态（自动设置状态描述）
     */
    public void setStatus(String status) {
        this.status = status;
        this.statusDesc = "0".equals(status) ? "正常" : "已删除";
    }

    /**
     * 编目属性值VO内部类
     */
    @ApiModel("编目属性值VO")
    @Getter
    @Setter
    public static class CatalogAttributeValueVO {

        /** 属性值ID */
        @ApiModelProperty("属性值ID")
        private Long valueId;

        /** 属性ID */
        @ApiModelProperty("属性ID")
        private Long attributeId;

        /** 属性名称 */
        @ApiModelProperty("属性名称")
        private String attributeName;

        /** 属性类型 */
        @ApiModelProperty("属性类型")
        private String attributeType;

        /** 属性值（数组格式） */
        @ApiModelProperty("属性值（数组格式）")
        private List<String> attributeValue;

        /** 属性颜色 */
        @ApiModelProperty("属性颜色")
        private String attributeColor;

        /** 排序 */
        @ApiModelProperty("排序")
        private Integer sortOrder;

        public CatalogAttributeValueVO() {}

        /**
         * 设置属性值（自动从字符串解析为数组）
         * 兼容数据库中的字符串格式（JSON数组或逗号分隔）
         * 
         * @param attributeValue 属性值（可以是字符串或已解析的数组）
         */
        public void setAttributeValue(Object attributeValue) {
            if (attributeValue == null) {
                this.attributeValue = new ArrayList<>();
            } else if (attributeValue instanceof String) {
                // 如果是字符串，解析为数组
                this.attributeValue = AttributeValueUtils.parseAttributeValue((String) attributeValue);
            } else if (attributeValue instanceof List) {
                // 如果已经是数组，直接使用
                this.attributeValue = (List<String>) attributeValue;
            } else {
                this.attributeValue = new ArrayList<>();
            }
        }
    }
}