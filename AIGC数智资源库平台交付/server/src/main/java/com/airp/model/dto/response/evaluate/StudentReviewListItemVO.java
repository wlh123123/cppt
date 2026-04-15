package com.airp.model.dto.response.evaluate;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 按人批阅列表项VO
 *
 * @author airp
 * @version 1.0
 * @since 2025/11/29
 */
@Data
@ApiModel("按人批阅列表项")
public class StudentReviewListItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("学生ID")
    private String studentId;

    @ApiModelProperty("学生姓名")
    private String studentName;

    @ApiModelProperty("提交ID")
    private Long submissionId;

    @ApiModelProperty("尝试次数")
    private Integer attemptNumber;

    @ApiModelProperty("成绩（总分）")
    private BigDecimal score;

    @ApiModelProperty("批阅状态（null=未提交，0=未批阅，1=批阅中，2=已批阅）")
    private Integer reviewStatus;

    @ApiModelProperty("最近提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date lastSubmitTime;

    @ApiModelProperty("批阅完成时间（仅在已批阅时有值）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reviewTime;

    @ApiModelProperty("作业ID")
    private Long homeworkId;

    @ApiModelProperty("作业名称")
    private String homeworkName;
}

