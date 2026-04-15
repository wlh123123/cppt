package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程分组批量删除请求
 *
 * @author airp
 * @date 2025-11-15
 */
@ApiModel("课程分组批量删除请求")
@Data
public class CourseGroupDeleteRequest {

    /**
     * 分组ID列表
     */
    @ApiModelProperty("分组ID列表")
    private List<Long> groupIds;
}




































