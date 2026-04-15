package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程学生分组删除请求
 */
@ApiModel("课程学生分组删除请求")
@Data
public class CourseStudentGroupDeleteRequest {

    /**
     * 分组ID列表
     */
    @ApiModelProperty("分组ID列表")
    private List<Long> groupIds;
}



























