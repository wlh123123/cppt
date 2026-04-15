package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@ApiModel("回复课程评论请求")
@Data
public class CourseCommentReplyRequest {

    @ApiModelProperty(value = "评论内容（富文本）", required = true)
    @NotBlank(message = "content不能为空")
    @Size(max = 10000, message = "评论内容长度不能超过10000个字符")
    private String content;

    @ApiModelProperty(value = "被回复的评论ID，可选")
    private Long replyToId;

    @ApiModelProperty(value = "是否公开：0否 1是，默认沿用父评论", example = "0")
    private Integer openFlag;
}







