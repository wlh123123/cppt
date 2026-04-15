package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 作业列表项VO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("作业列表项VO")
@Data
public class HomeworkListItemVO extends BaseResponseVO {

    /** 作业ID */
    @ApiModelProperty("作业ID")
    private Long homeworkId;

    /** 作业标题 */
    @ApiModelProperty("作业标题")
    private String homeworkTitle;

    /** 题目数量 */
    @ApiModelProperty("题目数量")
    private Integer questionCount;

    /** 总分 */
    @ApiModelProperty("总分")
    private BigDecimal totalScore;

    /** 引用状态 */
    @ApiModelProperty("引用状态")
    private Integer referenceStatus;

    /** 引用次数 */
    @ApiModelProperty("引用次数")
    private Integer referenceCount;

    /** 分组ID */
    @ApiModelProperty("分组ID")
    private Long categoryId;

    /** 分组名称 */
    @ApiModelProperty("分组名称")
    private String categoryName;
}






