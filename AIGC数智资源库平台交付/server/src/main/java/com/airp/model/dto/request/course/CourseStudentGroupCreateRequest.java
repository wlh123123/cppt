package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 课程学生分组创建请求
 */
@ApiModel("课程学生分组创建请求")
@Data
public class CourseStudentGroupCreateRequest {

    /**
     * 分组名称
     */
    @ApiModelProperty("分组名称")
    @Size(max = 50, message = "分组名称长度不能超过50个字符")
    private String groupName;
}



























