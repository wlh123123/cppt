package com.airp.model.dto.response.course;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 课程概述响应VO
 * 
 * @author airp
 */
@ApiModel("课程概述响应VO")
@Data
public class CourseSummaryVO extends BaseResponseVO {

    /** 概述ID */
    @ApiModelProperty("概述ID")
    private Long summaryId;

    /** 课程ID */
    @ApiModelProperty("课程ID")
    private Long courseId;

    /** 课程概述 */
    @ApiModelProperty("课程概述")
    private String courseOverview;

    /** 课程关键词 */
    @ApiModelProperty("课程关键词")
    private String courseKeywords;

    /** 授课目标 */
    @ApiModelProperty("授课目标")
    private String teachingObjectives;

    /** 预备知识 */
    @ApiModelProperty("预备知识")
    private String prerequisiteKnowledge;

    /** 参考资料 */
    @ApiModelProperty("参考资料")
    private String references;

    /** 状态（0正常 1停用） */
    @ApiModelProperty("状态（0正常 1停用）")
    private String status;

    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;

    public CourseSummaryVO() {
    }
}