package com.airp.model.entity.course;

import com.airp.common.core.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 课程评论实体
 */
@Getter
@Setter
@TableName("airp_course_comment")
public class AirpCourseComment extends BaseEntity {

    @TableId(value = "comment_id", type = IdType.AUTO)
    private Long commentId;

    private Long rootId;

    private Long parentId;

    private Long replyToId;

    private String studentId;

    private Long courseId;

    private Long catalogId;

    private Long resourceId;

    private Long homeworkId;

    private String content;

    private String openFlag;

    private String status;

    private String delFlag;
}


























