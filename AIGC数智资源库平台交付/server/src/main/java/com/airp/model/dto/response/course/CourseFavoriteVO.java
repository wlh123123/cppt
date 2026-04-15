package com.airp.model.dto.response.course;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 课程收藏视图对象
 *
 * <p>说明：继承 CourseVO，包含完整的课程信息，并增加收藏ID和收藏时间字段。</p>
 * @author Adam_
 */
@Data
@ApiModel("课程收藏视图对象")
public class CourseFavoriteVO extends CourseVO {

    /** 收藏ID */
    @ApiModelProperty("收藏ID")
    private Long favoriteId;

    /** 收藏时间 */
    @ApiModelProperty("收藏时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date favoriteTime;
}








