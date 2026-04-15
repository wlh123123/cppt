package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseCatalogHomework
 * 
 * <p>课程目录与作业关联实体，映射表 airp_course_catalog_homework。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_course_catalog_homework")
public class AirpCourseCatalogHomework extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 目录ID */
    private Long catalogId;

    /** 作业ID */
    private Long homeworkId;

    /** 是否必学（0否 1是） */
    private Integer isRequired;

    /** 关联知识点（JSON数组字符串） */
    private String knowledgePoint;

    /** 学生分组ID列表（JSON数组字符串） */
    private String groupIds;

    /** 排序值（越小越靠前） */
    private Integer sortOrder;

}

