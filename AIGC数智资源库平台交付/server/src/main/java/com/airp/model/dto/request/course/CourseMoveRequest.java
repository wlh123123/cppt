package com.airp.model.dto.request.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.util.List;

/**
 * 课程批量移动到分类请求对象
 */
@ApiModel("课程批量移动到分类请求")
@Data
public class CourseMoveRequest {

    /**
     * 课程ID数组
     */
    @ApiModelProperty("课程ID数组")
    private List<Long> courseIds;

    /**
     * 目标课程分类ID
     */
    @ApiModelProperty("目标课程分类ID")
    private Long targetCategoryId;

    /**
     * 目标课程分类名
     */
    @ApiModelProperty("目标课程分类名")
    @Size(max = 50, message = "目标课程分类名长度不能超过50个字符")
    private String targetCategoryName;

    public CourseMoveRequest() {
    }

    public CourseMoveRequest(List<Long> courseIds, Long targetCategoryId) {
        this.courseIds = courseIds;
        this.targetCategoryId = targetCategoryId;
    }
}


