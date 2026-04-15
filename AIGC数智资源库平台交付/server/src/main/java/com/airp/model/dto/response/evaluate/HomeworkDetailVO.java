package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.request.evaluate.QuestionCreateRequest;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 作业详情VO
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("作业详情VO")
@Data
public class HomeworkDetailVO {

    /** 作业ID */
    @ApiModelProperty("作业ID")
    private Long homeworkId;

    /** 作业标题 */
    @ApiModelProperty("作业标题")
    private String homeworkTitle;

    /** 作业内容 */
    @ApiModelProperty("作业内容")
    private String homeworkContent;

    /** 总分 */
    @ApiModelProperty("总分")
    private BigDecimal totalScore;

    /** 题目列表 */
    @ApiModelProperty("题目列表")
    private List<QuestionDetailVO> questions;

    /**
     * 题目详情
     */
    @ApiModel("题目详情")
    @Data
    public static class QuestionDetailVO {

        /** 题目ID */
        @ApiModelProperty("题目ID")
        private Long questionId;

        /** 题目标题 */
        @ApiModelProperty("题目标题")
        private String questionTitle;

        /** 题目内容（富文本） */
        @ApiModelProperty("题目内容（富文本）")
        private String questionContent;

        /** 题目类型 */
        @ApiModelProperty("题目类型")
        private String questionType;

        /** 难度 */
        @ApiModelProperty("难度")
        private Integer difficulty;

        /** 题目总分 */
        @ApiModelProperty("题目总分")
        private java.math.BigDecimal totalScore;

        /** 解析内容（富文本） */
        @ApiModelProperty("解析内容（富文本）")
        private String analysisContent;

        /** 作业顺序 */
        @ApiModelProperty("作业顺序")
        private Integer homeworkOrder;

        /** 作业分数 */
        @ApiModelProperty("作业分数")
        private BigDecimal homeworkScore;

        /** 是否必做 */
        @ApiModelProperty("是否必做")
        private Boolean isRequired;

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

        /** 填空题作业子项（空位分值配置） */
        @ApiModelProperty("填空题作业子项（空位分值配置）")
        private List<BlankSubDetailVO> blankSubs;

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

        /**
         * 填空题空位作业配置
         */
        @ApiModel("填空题空位作业配置")
        @Data
        public static class BlankSubDetailVO {

            /** 空位ID */
            @ApiModelProperty("空位ID")
            private Long subId;

            /** 空位名称 */
            @ApiModelProperty("空位名称")
            private String blankName;

            /** 空位在作业中的顺序 */
            @ApiModelProperty("空位在作业中的顺序")
            private Integer homeworkOrder;

            /** 空位在作业中的分值 */
            @ApiModelProperty("空位在作业中的分值")
            private BigDecimal homeworkScore;
        }
    }
}

