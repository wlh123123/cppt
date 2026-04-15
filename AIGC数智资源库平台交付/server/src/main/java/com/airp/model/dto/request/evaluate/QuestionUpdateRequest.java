package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 题目更新请求（统一题型结构，不支持改题型）
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("题目更新请求")
@Data
public class QuestionUpdateRequest {

    /**
     * 题目标题
     */
    @ApiModelProperty("题目标题")
    @Size(max = 500, message = "题目标题长度不能超过500个字符")
    private String questionTitle;

    /**
     * 题目内容
     */
    @ApiModelProperty("题目内容")
    @Size(max = 5000, message = "题目内容长度不能超过5000个字符")
    private String questionContent;

    /**
     * 难度
     */
    @ApiModelProperty("难度")
    private Integer difficulty;

    /**
     * 总分
     */
    @ApiModelProperty("总分")
    private BigDecimal totalScore;

    /**
     * 解析内容
     */
    @ApiModelProperty("解析内容")
    @Size(max = 5000, message = "解析内容长度不能超过5000个字符")
    private String analysisContent;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    /**
     * 判断题数据
     */
    @ApiModelProperty("判断题数据")
    private QuestionCreateRequest.TrueFalseData trueFalseData;

    /**
     * 选择题数据
     */
    @ApiModelProperty("选择题数据")
    private QuestionCreateRequest.ChoiceData choiceData;

    /**
     * 填空题数据
     */
    @ApiModelProperty("填空题数据")
    private QuestionCreateRequest.FillData fillData;

    /**
     * 问答题数据
     */
    @ApiModelProperty("问答题数据")
    private QuestionCreateRequest.EssayData essayData;

    /**
     * 材料题数据
     */
    @ApiModelProperty("材料题数据")
    private QuestionCreateRequest.MaterialData materialData;
}


