package com.airp.model.dto.response.evaluate;

import com.airp.model.dto.common.HomeworkSnapshot;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 学生提交详情VO
 */
@Data
@ApiModel("学生提交详情")
public class HomeworkSubmissionDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("提交基本信息")
    private SubmissionInfo submission;

    @ApiModelProperty("作业快照（结构 + 作答 + 批阅）")
    private HomeworkSnapshot homeworkSnapshot;

    @Data
    @ApiModel("提交基本信息")
    public static class SubmissionInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long submissionId;
        private Long homeworkId;
        private String homeworkTitle;
        private Long courseId;
        private Long catalogId;
        private Long studentId;
        private String studentName;
        private Integer attemptNumber;
        private Integer submissionStatus;
        private Integer reviewStatus;
        private Date startTime;
        private Date submitTime;
        private Integer timeUsed;
        private BigDecimal totalScore;
        private BigDecimal objectiveScore;
        private BigDecimal subjectiveScore;
    }
}













