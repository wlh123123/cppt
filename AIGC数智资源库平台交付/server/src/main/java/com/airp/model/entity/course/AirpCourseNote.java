package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpCourseNote
 *
 * <p>课程笔记实体，对应表 airp_course_note。</p>
 */
@Getter
@Setter
@TableName("airp_course_note")
public class AirpCourseNote extends BaseEntity {

    /** 笔记ID */
    @TableId(value = "note_id", type = IdType.AUTO)
    private Long noteId;

    /** 学生ID */
    private String studentId;

    /** 课程ID，0表示个人笔记 */
    private Long courseId;

    /** 课程目录ID，0表示无目录 */
    private Long catalogId;

    /** 资源ID，0表示无资源 */
    private Long resourceId;

    /** 作业ID，0表示无作业 */
    private Long homeworkId;

    /** 笔记标题 */
    private String noteTitle;

    /** 笔记内容 */
    private String content;

    /** 笔记类型：1个人笔记 2课程笔记 */
    private String noteType;

    /** 是否公开：0否 1是 */
    private String openFlag;

    /** 状态（0正常 1停用） */
    private String status;

    /** 删除标志（0存在 2删除） */
    private String delFlag;
}

