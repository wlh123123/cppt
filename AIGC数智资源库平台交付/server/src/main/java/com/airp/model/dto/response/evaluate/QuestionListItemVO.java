package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 题目列表项VO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("题目列表项VO")
@Data
public class QuestionListItemVO extends BaseResponseVO {

    /** 题目ID */
    @ApiModelProperty("题目ID")
    private Long questionId;

    /** 题目标题 */
    @ApiModelProperty("题目标题")
    private String questionTitle;

    /** 难度 */
    @ApiModelProperty("难度")
    private Integer difficulty;

    /** 题目类型 */
    @ApiModelProperty("题目类型")
    private String questionType;

    /** 总分 */
    @ApiModelProperty("总分")
    private BigDecimal totalScore;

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












