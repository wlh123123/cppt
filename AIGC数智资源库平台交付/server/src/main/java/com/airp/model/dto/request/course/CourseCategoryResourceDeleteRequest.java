package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程目录资源删除请求
 */
@ApiModel("课程目录资源删除请求")
@Data
public class CourseCategoryResourceDeleteRequest {

    /**
     * 资源ID列表
     */
    @ApiModelProperty("资源ID列表")
    private List<Long> resourceIds;
}



























