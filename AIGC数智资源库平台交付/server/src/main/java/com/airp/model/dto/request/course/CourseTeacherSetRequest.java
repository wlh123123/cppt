package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.util.List;

/**
 * 课程教师设置请求
 */
@ApiModel("课程教师设置请求")
@Data
public class CourseTeacherSetRequest {

    /**
     * 操作类型：add/del/over
     */
    @ApiModelProperty("操作类型：add/del/over")
    @Size(max = 20, message = "操作类型长度不能超过20个字符")
    private String action;

    /**
     * 教师ID列表
     */
    @ApiModelProperty("教师ID列表")
    private List<String> teacherIds;

    /**
     * 负责人ID列表
     */
    @ApiModelProperty("负责人ID列表")
    private List<String> incharge;
}



























