package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程学生分组删除学生请求
 */
@ApiModel("课程学生分组删除学生请求")
@Data
public class CourseStudentGroupStudentsDeleteRequest {

    /**
     * 学生ID列表
     */
    @ApiModelProperty("学生ID列表")
    private List<String> studentIds;
}



























