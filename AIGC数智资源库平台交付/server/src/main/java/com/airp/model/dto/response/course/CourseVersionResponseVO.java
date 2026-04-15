package com.airp.model.dto.response.course;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 课程子版本响应DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("课程子版本响应DTO")
@Data
public class CourseVersionResponseVO {

    /** 版本ID */
    @ApiModelProperty("版本ID")
    private Long versionId;

    /** 原始课程ID */
    @ApiModelProperty("原始课程ID")
    private Long originalCourseId;

    /** 版本课程ID */
    @ApiModelProperty("版本课程ID")
    private Long versionCourseId;

    /** 版本编码 */
    @ApiModelProperty("版本编码")
    private String versionCode;

    /** 版本名称 */
    @ApiModelProperty("版本名称")
    private String versionName;

    /** 版本描述 */
    @ApiModelProperty("版本描述")
    private String versionDescription;

    /** 是否当前版本 */
    @ApiModelProperty("是否当前版本")
    private Integer isCurrent;

    public CourseVersionResponseVO() {
    }
}













