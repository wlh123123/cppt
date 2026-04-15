package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程目录资源更新请求
 */
@ApiModel("课程目录资源更新请求")
@Data
public class CourseCategoryResourceUpdateRequest {

    /**
     * 是否必学(0/1)
     */
    @ApiModelProperty("是否必学(0/1)")
    private Integer isRequired;

    /**
     * 关联知识点（数组）
     */
    @ApiModelProperty("关联知识点（数组）")
    private List<String> knowledgePoint;
}


