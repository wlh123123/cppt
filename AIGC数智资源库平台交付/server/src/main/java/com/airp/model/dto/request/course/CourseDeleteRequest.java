package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 课程删除请求对象
 * 
 * @author airp
 */
@ApiModel("课程删除请求")
@Data
public class CourseDeleteRequest {
    
    /**
     * 课程ID数组
     */
    @ApiModelProperty("课程ID数组")
    private List<Long> courseIds;
    
    public CourseDeleteRequest() {
    }
    
    public CourseDeleteRequest(List<Long> courseIds) {
        this.courseIds = courseIds;
    }
}


























