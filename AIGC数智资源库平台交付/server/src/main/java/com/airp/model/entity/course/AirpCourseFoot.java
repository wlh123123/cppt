package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseFoot
 *
 * <p>课程足迹实体，对应表 airp_course_foot，用于记录学生访问课程/目录/资源/作业的情况。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/17
 */
@Getter
@Setter
@TableName("airp_course_foot")
public class AirpCourseFoot extends BaseEntity {

    /** 足迹ID */
    @TableId(value = "foot_id", type = IdType.AUTO)
    private Long footId;

    /** 学生ID */
    private String studentId;

    /** 课程ID */
    private Long courseId;

    /** 课程目录ID，未指定时为0 */
    private Long catalogId;

    /** 资源ID，未指定时为0 */
    private Long resourceId;

    /** 作业ID，未指定时为0 */
    private Long homeworkId;

    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;
}


























