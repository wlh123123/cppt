package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程学生移动请求
 */
@ApiModel("课程学生移动请求")
@Data
public class CourseStudentMoveRequest {

    /**
     * 来源分组ID，可为空或0
     */
    @ApiModelProperty("来源分组ID，可为空或0")
    private Long sourceGroupId;

    /**
     * 目标分组ID
     */
    @ApiModelProperty("目标分组ID")
    private Long targetGroupId;

    /**
     * 学生ID列表
     */
    @ApiModelProperty("学生ID列表")
    private List<String> studentIds;
}



























