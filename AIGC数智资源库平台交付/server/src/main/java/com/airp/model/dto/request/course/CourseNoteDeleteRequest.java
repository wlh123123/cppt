package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@ApiModel("删除课程笔记请求")
@Data
public class CourseNoteDeleteRequest {

    @ApiModelProperty(value = "笔记ID集合", required = true)
    @NotEmpty(message = "noteIds不能为空")
    private List<Long> noteIds;
}


























