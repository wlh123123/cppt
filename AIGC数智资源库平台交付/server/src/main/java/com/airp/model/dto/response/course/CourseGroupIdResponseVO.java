package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 课程分组ID响应DTO
 *
 * @author airp
 * @date 2025-11-15
 */
@ApiModel("课程分组ID响应DTO")
@Data
public class CourseGroupIdResponseVO {

    /** 分组ID */
    @ApiModelProperty("分组ID")
    private Long groupId;

    public CourseGroupIdResponseVO(Long groupId) {
        this.groupId = groupId;
    }
}




































