package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 课程评论创建响应
 */
@ApiModel("课程评论创建响应")
@Data
public class CourseCommentCreateResponseVO {

    @ApiModelProperty("评论ID")
    private Long commentId;

    public CourseCommentCreateResponseVO() {
    }

    public CourseCommentCreateResponseVO(Long commentId) {
        this.commentId = commentId;
    }
}






















