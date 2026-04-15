package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 课程分组创建请求
 *
 * @author airp
 * @date 2025-11-15
 */
@ApiModel("课程分组创建请求")
@Data
public class CourseGroupCreateRequest {

    /**
     * 分组名称
     */
    @ApiModelProperty("分组名称")
    @NotBlank(message = "分组名称不能为空")
    @Size(max = 50, message = "分组名称长度不能超过50个字符")
    private String groupName;

    /**
     * 父分组ID
     */
    @ApiModelProperty("父分组ID")
    private Long parentId;

    /**
     * 课程类型：course=普通课程，micro_course=微课（不传默认为course）
     */
    @ApiModelProperty("课程类型：course=普通课程，micro_course=微课（不传默认为course）")
    @Size(max = 20, message = "课程类型长度不能超过20个字符")
    private String courseType;
}


























