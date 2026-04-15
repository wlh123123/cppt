package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 课程移动响应DTO
 * 
 * @author airp
 */
@ApiModel("课程移动响应DTO")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseMoveResponseVO {

    /** 成功移动的课程数量 */
    @ApiModelProperty("成功移动的课程数量")
    private Integer successCount;
}











