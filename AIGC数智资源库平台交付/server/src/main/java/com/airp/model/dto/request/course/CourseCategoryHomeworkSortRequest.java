package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程目录作业排序请求
 */
@ApiModel("课程目录作业排序请求")
@Data
public class CourseCategoryHomeworkSortRequest {

    /**
     * 关联ID列表（按新顺序排列）
     */
    @ApiModelProperty("关联ID列表（按新顺序排列）")
    private List<Long> relationIds;
}













