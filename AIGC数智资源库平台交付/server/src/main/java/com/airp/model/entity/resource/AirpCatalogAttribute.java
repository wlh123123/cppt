package com.airp.model.entity.resource;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import com.airp.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCatalogAttribute
 * 
 * <p>编目属性实体类</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/14
 */
@Getter
@Setter
@TableName("airp_catalog_attribute")
public class AirpCatalogAttribute extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 属性ID */
    @TableId(type = IdType.AUTO)
    private Long attributeId;

    /** 编目ID */
    private Long catalogId;

    /** 属性名称 */
    private String attributeName;

    /** 属性类型(input=文本, radio=单选, checkbox=多选) */
    private String attributeType;

    /** 属性值(文本类型为字符串, 单选/多选类型为JSON数组) */
    private String attributeValue;

    /** 属性颜色(用于前端显示) */
    private String attributeColor;

    /** 排序字段 */
    private Integer sortOrder;

    /** 状态(0正常 1删除) */
    private String status;

    /** 搜索值 - 不存在于数据库表中 */
    @TableField(exist = false)
    private String searchValue;

    /** 备注 - 不存在于数据库表中 */
    @TableField(exist = false)
    private String remark;

    /** 请求参数 - 不存在于数据库表中 */
    @TableField(exist = false)
    private String params;

    public AirpCatalogAttribute() {
        super();
        this.status = "0"; // 默认正常
        this.sortOrder = 0; // 默认排序
    }

    @Override
    public String toString() {
        return "AirpCatalogAttribute{" +
                "attributeId=" + attributeId +
                ", catalogId=" + catalogId +
                ", attributeName='" + attributeName + '\'' +
                ", attributeType='" + attributeType + '\'' +
                ", attributeValue='" + attributeValue + '\'' +
                ", attributeColor='" + attributeColor + '\'' +
                ", sortOrder=" + sortOrder +
                ", status='" + status + '\'' +
                '}';
    }
}