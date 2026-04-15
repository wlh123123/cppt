package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@ApiModel("创建课程评论请求")
@Data
public class CourseCommentCreateRequest {

    @ApiModelProperty(value = "评论内容（富文本）", required = true)
    @NotBlank(message = "content不能为空")
    @Size(max = 10000, message = "评论内容长度不能超过10000个字符")
    private String content;

    @ApiModelProperty(value = "课程ID，0表示不关联")
    private Long courseId;

    @ApiModelProperty(value = "课程目录ID，0表示不关联")
    private Long catalogId;

    @ApiModelProperty(value = "资源ID，0表示不关联")
    private Long resourceId;

    @ApiModelProperty(value = "作业ID，0表示不关联")
    private Long homeworkId;

    @ApiModelProperty(value = "是否公开：0否 1是，默认0", example = "0")
    private Integer openFlag;
}







