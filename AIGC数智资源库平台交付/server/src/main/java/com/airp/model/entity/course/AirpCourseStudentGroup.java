package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseStudentGroup
 * 
 * <p>课程学生分组实体，映射表 airp_course_student_group。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_course_student_group")
public class AirpCourseStudentGroup extends BaseEntity {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 分组名称 */
    private String groupName;
    
    /** 课程ID */
    private Long courseId;
    
    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

}
























