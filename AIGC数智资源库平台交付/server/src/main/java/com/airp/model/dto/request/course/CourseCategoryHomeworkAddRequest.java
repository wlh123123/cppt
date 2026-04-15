package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程目录作业添加请求
 */
@ApiModel("课程目录作业添加请求")
@Data
public class CourseCategoryHomeworkAddRequest {

    /**
     * 作业ID列表
     */
    @ApiModelProperty("作业ID列表")
    private List<Long> homeworkIds;
}



























