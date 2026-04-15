package com.airp.model.entity.resource;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.airp.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpResourceCatalogValue
 * 
 * <p>资源编目属性值实体，用于存储资源详情中填写的动态编目属性值，支持编辑与版本管理。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Getter
@Setter
@TableName("airp_resource_catalog_value")
public class AirpResourceCatalogValue extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 属性值ID */
    @TableId(value = "value_id", type = IdType.AUTO)
    private Long valueId;

    /** 关联ID（关联airp_resource_catalog表） */
    @TableField("relation_id")
    private Long relationId;

    /** 资源ID */
    @TableField("resource_id")
    private Long resourceId;

    /** 编目ID */
    @TableField("catalog_id")
    private Long catalogId;

    /** 属性ID（关联airp_catalog_attribute表） */
    @TableField("attribute_id")
    private Long attributeId;

    /** 用户填写的属性值（支持长文本、JSON等） */
    @TableField("attribute_value")
    private String attributeValue;

    /** 状态(0正常 1删除) */
    @TableField("status")
    private String status;

    /** 属性名称（冗余字段，方便查询显示） */
    @TableField(exist = false)
    private String attributeName;

    /** 属性类型（冗余字段，方便表单渲染） */
    @TableField(exist = false)
    private String attributeType;

    /** 编目名称（冗余字段，方便显示） */
    @TableField(exist = false)
    private String catalogName;

    public AirpResourceCatalogValue() {
        super();
        this.status = "0"; // 默认正常状态
    }

    public AirpResourceCatalogValue(Long relationId, Long resourceId, Long catalogId, Long attributeId, String attributeValue) {
        this();
        this.relationId = relationId;
        this.resourceId = resourceId;
        this.catalogId = catalogId;
        this.attributeId = attributeId;
        this.attributeValue = attributeValue;
    }


    @Override
    public String toString() {
        return "AirpResourceCatalogValue{" +
                "valueId=" + valueId +
                ", relationId=" + relationId +
                ", resourceId=" + resourceId +
                ", catalogId=" + catalogId +
                ", attributeId=" + attributeId +
                ", attributeValue='" + attributeValue + '\'' +
                ", status='" + status + '\'' +
                ", attributeName='" + attributeName + '\'' +
                ", attributeType='" + attributeType + '\'' +
                ", catalogName='" + catalogName + '\'' +
                '}';
    }
}