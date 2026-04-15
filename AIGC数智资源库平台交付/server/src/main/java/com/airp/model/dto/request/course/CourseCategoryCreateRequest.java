package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 创建课程目录请求
 */
@ApiModel("创建课程目录请求")
@Data
public class CourseCategoryCreateRequest {

    /**
     * 目录名称
     */
    @ApiModelProperty("目录名称")
    @Size(max = 50, message = "目录名称长度不能超过50个字符")
    private String categoryName;

    /**
     * 父目录ID，根为null
     */
    @ApiModelProperty("父目录ID，根为null")
    private Long parentId;
}


























