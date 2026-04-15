package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程目录作业更新请求
 */
@ApiModel("课程目录作业更新请求")
@Data
public class CourseCategoryHomeworkUpdateRequest {

    /**
     * 是否必学(0否 1是)
     */
    @ApiModelProperty("是否必学(0否 1是)")
    private Integer isRequired;
    
    /**
     * 关联知识点（字符串数组）
     */
    @ApiModelProperty("关联知识点（字符串数组）")
    private List<String> knowledgePoint;
    
    /**
     * 学生分组ID数组
     */
    @ApiModelProperty("学生分组ID数组")
    private List<Long> groupIds;
}


