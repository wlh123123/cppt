package com.airp.model.entity.resource;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.airp.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 资源标签关联实体类
 * 用于建立资源与标签之间的多对多关联关系
 * 支持在资源详情中添加和删除标签关联
 * 
 * @author airp
 */
@Getter
@Setter
@TableName("airp_resource_tag")
public class AirpResourceTag extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @TableId(value = "relation_id", type = IdType.AUTO)
    private Long relationId;

    /** 资源ID */
    @TableField("resource_id")
    private Long resourceId;

    /** 标签ID */
    @TableField("tag_id")
    private Long tagId;

    /** 状态(0正常 1删除) */
    @TableField("status")
    private String status;

    /** 
     * 覆写BaseEntity中的字段，排除数据库表中不存在的字段
     * airp_resource_tag表中没有search_value和params字段
     */
    @TableField(exist = false)
    private String searchValue;
    
    @TableField(exist = false)
    private String params;

	/** 关联的标签实体（仅用于查询拼接映射，不落库） */
	@TableField(exist = false)
	private AirpTag tag;

    public AirpResourceTag() {
        super();
        this.status = "0"; // 默认正常
    }

    public AirpResourceTag(Long resourceId, Long tagId) {
        this();
        this.resourceId = resourceId;
        this.tagId = tagId;
    }


    @Override
    public String toString() {
        return "AirpResourceTag{" +
                "relationId=" + relationId +
                ", resourceId=" + resourceId +
                ", tagId=" + tagId +
                ", status='" + status + '\'' +
                '}';
    }
}