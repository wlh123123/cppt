package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@ApiModel("删除课程评论请求")
@Data
public class CourseCommentDeleteRequest {

    @ApiModelProperty(value = "评论ID集合", required = true)
    @NotEmpty(message = "commentIds不能为空")
    private List<Long> commentIds;
}


























