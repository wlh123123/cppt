package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseStudentGroupRelation
 * 
 * <p>课程学生分组关联实体，映射表 airp_course_student_group_relation。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_course_student_group_relation")
public class AirpCourseStudentGroupRelation extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 课程ID */
    private Long courseId;
    
    /** 学生ID */
    private String studentId;
    
    /** 分组ID（为空表示未分组） */
    private Long groupId;

}
























