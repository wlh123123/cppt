package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseCatalogResource
 * 
 * <p>课程目录与资源关联实体，映射表 airp_course_catalog_resource。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_course_catalog_resource")
public class AirpCourseCatalogResource extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 课程目录ID */
    private Long catalogId;

    /** 资源ID */
    private Long resourceId;

    /** 是否必学（0 否，1 是） */
    private Integer isRequired;

    /** 排序值（越小越靠前） */
    private Integer sortOrder;

    /** 关联知识点（JSON 数组字符串） */
    private String knowledgePoint;

}

