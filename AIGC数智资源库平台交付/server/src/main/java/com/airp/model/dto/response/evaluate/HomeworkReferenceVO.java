package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 作业引用VO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("作业引用VO")
@Data
public class HomeworkReferenceVO extends BaseResponseVO {

    /** 课程ID */
    @ApiModelProperty("课程ID")
    private Long courseId;

    /** 课程名称 */
    @ApiModelProperty("课程名称")
    private String courseName;
}






















