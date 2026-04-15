package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.request.evaluate.QuestionCreateRequest;
import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 题目详情VO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("题目详情VO")
@Data
public class QuestionDetailVO extends BaseResponseVO {

    /** 题目ID */
    @ApiModelProperty("题目ID")
    private Long questionId;

    /** 分组ID */
    @ApiModelProperty("题目所属分组ID")
    private Long categoryId;

    /** 分组名称 */
    @ApiModelProperty("题目所属分组名称")
    private String categoryName;

    /** 题目标题 */
    @ApiModelProperty("题目标题")
    private String questionTitle;

    /** 题目内容 */
    @ApiModelProperty("题目内容")
    private String questionContent;

    /** 题目类型 */
    @ApiModelProperty("题目类型")
    private String questionType;

    /** 难度 */
    @ApiModelProperty("难度")
    private Integer difficulty;

    /** 总分 */
    @ApiModelProperty("总分")
    private BigDecimal totalScore;

    /** 解析内容 */
    @ApiModelProperty("解析内容")
    private String analysisContent;

    /** 引用次数 */
    @ApiModelProperty("引用次数")
    private Integer referenceCount;

    /** 状态 */
    @ApiModelProperty("状态")
    private String status;

    /** 备注 */
    @ApiModelProperty("备注")
    private String remark;

    /** 判断题数据 */
    @ApiModelProperty("判断题数据")
    private QuestionCreateRequest.TrueFalseData trueFalseData;

    /** 选择题数据 */
    @ApiModelProperty("选择题数据")
    private QuestionCreateRequest.ChoiceData choiceData;

    /** 填空题数据 */
    @ApiModelProperty("填空题数据")
    private QuestionCreateRequest.FillData fillData;

    /** 问答题数据 */
    @ApiModelProperty("问答题数据")
    private QuestionCreateRequest.EssayData essayData;

    /** 材料题数据 */
    @ApiModelProperty("材料题数据")
    private MaterialDetailData materialData;

    /**
     * 材料题详情数据
     * 包含子题目完整详情
     */
    @ApiModel("材料题详情数据")
    @Data
    public static class MaterialDetailData {

        /** 子题目详情列表 */
        @ApiModelProperty("子题目详情列表")
        private List<QuestionDetailVO> subQuestions;
    }
}

