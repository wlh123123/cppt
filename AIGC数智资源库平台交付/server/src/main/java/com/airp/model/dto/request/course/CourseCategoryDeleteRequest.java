package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 批量删除课程目录请求
 */
@ApiModel("批量删除课程目录请求")
@Data
public class CourseCategoryDeleteRequest {

    /**
     * 目录ID列表
     */
    @ApiModelProperty("目录ID列表")
    private List<Long> categoryIds;
}


























