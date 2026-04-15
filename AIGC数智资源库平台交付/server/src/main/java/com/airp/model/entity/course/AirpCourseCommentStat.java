package com.airp.model.entity.course;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * 评论互动统计实体
 */
@Getter
@Setter
@TableName("airp_course_comment_stat")
public class AirpCourseCommentStat {

    @TableId(value = "comment_id")
    private Long commentId;

    private Long viewCount;

    private Long replyCount;

    private Long likeCount;

    private Long shareCount;

    private java.util.Date updateTime;
}


























