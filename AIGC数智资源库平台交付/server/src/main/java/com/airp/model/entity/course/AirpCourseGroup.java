package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * AirpCourseGroup
 *
 * <p>课程分组实体，映射表 airp_course_group。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/15
 */
@Getter
@Setter
@TableName("airp_course_group")
public class AirpCourseGroup extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 分组ID */
    @TableId(type = IdType.AUTO)
    private Long groupId;

    /** 父分组ID（0表示顶级分组） */
    private Long parentId;

    /** 分组名称 */
    private String groupName;

    /** 课程类型：0=普通课程，1=微课 */
    private String courseType;

    /** 删除标志（0=存在 2=删除） */
    private String delFlag;

    /** 子节点列表（仅用于前端展示，不持久化） */
    @TableField(exist = false)
    private List<AirpCourseGroup> children;

    // 排除BaseEntity中不需要的字段
    /** 搜索值（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String searchValue;

    /** 扩展参数（继承自BaseEntity，此处排除持久化） */
    @TableField(exist = false)
    private String params;
}


