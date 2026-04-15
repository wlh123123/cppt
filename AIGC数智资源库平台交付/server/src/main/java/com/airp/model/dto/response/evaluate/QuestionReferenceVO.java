package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 题目引用的作业信息
 *
 * @author airp
 * @since 2025/11/10
 */
@Data
@ApiModel("题目引用作业VO")
public class QuestionReferenceVO extends BaseResponseVO {

    @ApiModelProperty("作业ID")
    private Long homeworkId;

    @ApiModelProperty("作业标题")
    private String homeworkTitle;

    @ApiModelProperty("作业内容")
    private String homeworkContent;

    @ApiModelProperty("作业总分")
    private BigDecimal totalScore;

    @ApiModelProperty("题目序号")
    private Integer homeworkOrder;

    @ApiModelProperty("题目分值")
    private BigDecimal homeworkScore;

    @ApiModelProperty("是否必答题（0否 1是）")
    private Boolean isRequired;

    @ApiModelProperty("作业题目数量")
    private Integer questionCount;
}






















