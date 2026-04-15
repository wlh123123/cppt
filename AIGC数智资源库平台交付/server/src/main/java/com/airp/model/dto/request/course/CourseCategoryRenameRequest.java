package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 重命名课程目录请求
 */
@ApiModel("重命名课程目录请求")
@Data
public class CourseCategoryRenameRequest {

    /**
     * 目录名称
     */
    @ApiModelProperty("目录名称")
    @Size(max = 50, message = "目录名称长度不能超过50个字符")
    private String categoryName;
}


























