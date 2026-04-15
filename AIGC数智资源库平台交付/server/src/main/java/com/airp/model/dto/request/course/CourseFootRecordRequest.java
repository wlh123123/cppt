package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * CourseFootRecordRequest
 *
 * <p>记录课程足迹的请求体，课程ID必填，其余标识可选。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/17
 */
@ApiModel("课程足迹记录请求")
@Data
public class CourseFootRecordRequest {

    @ApiModelProperty(value = "课程ID", required = true)
    @NotNull(message = "courseId不能为空")
    private Long courseId;

    @ApiModelProperty(value = "课程目录ID，可不传")
    private Long catalogId;

    @ApiModelProperty(value = "课程资源ID，可不传")
    private Long resourceId;

    @ApiModelProperty(value = "课程作业ID，可不传")
    private Long homeworkId;
}


























