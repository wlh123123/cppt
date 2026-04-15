package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseTeacherRelation
 * 
 * <p>课程-教师关联实体，映射表 airp_course_teacher_relation。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/28
 */
@Getter
@Setter
@TableName("airp_course_teacher_relation")
public class AirpCourseTeacherRelation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 课程ID */
    private Long courseId;
    
    /** 教师ID */
    private String teacherId;
    
    /** 是否负责人：0-否 1-是 */
    private String isIncharge;
}






















