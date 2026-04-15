package com.airp.model.entity.course;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.airp.common.core.domain.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * AirpCourseCatalog
 * 
 * <p>课程目录实体，支持树形结构，映射表 airp_course_catalog。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_course_catalog")
public class AirpCourseCatalog extends BaseEntity {
    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 课程ID */
    private Long courseId;
    /** 父目录ID（根节点为null） */
    private Long parentId;
    /** 目录名称 */
    private String name;
    /** 排序值（越小越靠前） */
    private Integer sortOrder;
    /** 状态（0 正常，1 删除/禁用） */
    private String status;

    /** 子节点列表（仅用于前端展示，不持久化） */
    @TableField(exist = false)
    private List<AirpCourseCatalog> children;
    
    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;
    
    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;
    
    /** 备注（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String remark;

    
}

