package com.airp.model.entity.resource;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.airp.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 资源编目关联实体类
 * 用于建立资源与编目之间的多对多关联关系
 * 支持在资源详情中添加、编辑和删除编目关联
 * 
 * @author airp
 */
@Getter
@Setter
@TableName("airp_resource_catalog")
public class AirpResourceCatalog extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 关联ID */
    @TableId(value = "relation_id", type = IdType.AUTO)
    private Long relationId;

    /** 资源ID */
    @TableField("resource_id")
    private Long resourceId;

    /** 编目ID */
    @TableField("catalog_id")
    private Long catalogId;

    /** 关联时间 */
    @TableField("relation_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date relationTime;

    /** 状态(0正常 1删除) */
    @TableField("status")
    private String status;

    /** 
     * 覆写BaseEntity中的字段，排除数据库表中不存在的字段
     * airp_resource_catalog表中没有search_value和params字段
     */
    @TableField(exist = false)
    private String searchValue;
    
    @TableField(exist = false)
    private String params;

    public AirpResourceCatalog() {
        super();
        this.status = "0"; // 默认正常
        this.relationTime = new Date(); // 默认当前时间
    }

    public AirpResourceCatalog(Long resourceId, Long catalogId) {
        this();
        this.resourceId = resourceId;
        this.catalogId = catalogId;
    }


    @Override
    public String toString() {
        return "AirpResourceCatalog{" +
                "relationId=" + relationId +
                ", resourceId=" + resourceId +
                ", catalogId=" + catalogId +
                ", relationTime=" + relationTime +
                ", status='" + status + '\'' +
                '}';
    }
}