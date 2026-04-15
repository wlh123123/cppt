package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 按学生批阅（整份作业）请求
 *
 * @author airp
 * @date 2025-01-28
 */
@Data
@ApiModel("按学生批阅（整份作业）请求")
public class SubmissionReviewRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 整份作业批阅评语 */
    @ApiModelProperty("整份作业批阅评语")
    private String reviewComment;

    /** 题目批阅结果数组 */
    @ApiModelProperty(value = "题目批阅结果数组", required = true)
    @NotEmpty(message = "题目批阅结果不能为空")
    @Valid
    private List<QuestionReviewItem> questions;

    /**
     * 题目批阅项
     */
    @Data
    @ApiModel("题目批阅项")
    public static class QuestionReviewItem implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 题目ID */
        @ApiModelProperty(value = "题目ID", required = true)
        @NotNull(message = "题目ID不能为空")
        private Long questionId;

        /** 子题/空位ID（材料题子题或填空空位时使用） */
        @ApiModelProperty("子题/空位ID（材料题子题或填空空位时使用）")
        private Long subId;

        /** 本题/子题得分（可为空：为空时表示暂不批阅该题/子题） */
        @ApiModelProperty(value = "本题/子题得分（可为空：为空时表示暂不批阅该题/子题）")
        private BigDecimal reviewScore;

        /** 题目/子题批阅评语 */
        @ApiModelProperty("题目/子题批阅评语")
        private String reviewComment;

        /** 客观题判定（单选、多选、判断等） */
        @ApiModelProperty("客观题判定（单选、多选、判断等）")
        private Boolean isCorrect;

        /** 批阅来源标识（1=手动批阅，2=AI/自动批阅，默认1） */
        @ApiModelProperty("批阅来源标识（1=手动批阅，2=AI/自动批阅，默认1）")
        private Integer reviewSource = 1;

        /** 材料题子题的批阅数组 */
        @ApiModelProperty("材料题子题的批阅数组")
        @Valid
        private List<QuestionReviewItem> subs;

        /** 填空子项批阅数组 */
        @ApiModelProperty("填空子项批阅数组")
        @Valid
        private List<BlankSubReviewItem> blankSubs;
    }

    /**
     * 填空子项批阅项
     */
    @Data
    @ApiModel("填空子项批阅项")
    public static class BlankSubReviewItem implements Serializable {

        private static final long serialVersionUID = 1L;

        /** 空位ID */
        @ApiModelProperty(value = "空位ID", required = true)
        @NotNull(message = "空位ID不能为空")
        private Long subId;

        /** 得分（可为空：为空时表示暂不批阅该空位） */
        @ApiModelProperty(value = "得分（可为空：为空时表示暂不批阅该空位）")
        private BigDecimal reviewScore;

        /** 批阅评语 */
        @ApiModelProperty("批阅评语")
        private String reviewComment;

        /** 批阅来源标识（1=手动批阅，2=AI/自动批阅，默认1） */
        @ApiModelProperty("批阅来源标识（1=手动批阅，2=AI/自动批阅，默认1）")
        private Integer reviewSource = 1;
    }
}








