package com.airp.model.dto.response.evaluate;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 按学生批阅（整份作业）响应
 *
 * @author airp
 * @date 2025-01-28
 */
@Data
@ApiModel("按学生批阅（整份作业）响应")
public class SubmissionReviewResponseVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 更新的题目数量 */
    @ApiModelProperty("更新的题目数量")
    private Integer updatedQuestions;

    /** 提交信息 */
    @ApiModelProperty("提交信息")
    private SubmissionInfo submission;

    /**
     * 提交信息
     */
    @Data
    @ApiModel("提交信息")
    public static class SubmissionInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("提交ID")
        private Long submissionId;

        @ApiModelProperty("批阅状态（0未批阅 1批阅中 2已完成）")
        private Integer reviewStatus;

        @ApiModelProperty("批阅完成时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date reviewTime;

        @ApiModelProperty("总分")
        private BigDecimal totalScore;

        @ApiModelProperty("客观题得分")
        private BigDecimal objectiveScore;

        @ApiModelProperty("主观题得分")
        private BigDecimal subjectiveScore;
    }
}


