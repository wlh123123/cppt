package com.airp.model.entity.course;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 评论点赞实体
 */
@Getter
@Setter
@TableName("airp_course_comment_like")
public class AirpCourseCommentLike {

    @TableId(value = "like_id", type = IdType.AUTO)
    private Long likeId;

    private Long commentId;

    private String studentId;

    private String createBy;

    private String createUser;

    private Date createTime;

    private Date updateTime;
}


























