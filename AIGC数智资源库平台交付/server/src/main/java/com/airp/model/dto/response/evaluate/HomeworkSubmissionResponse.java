package com.airp.model.dto.response.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * HomeworkSubmissionResponse
 *
 * <p>学习端提交作答接口的响应体。</p>
 */
@Data
@ApiModel("学习端提交作答响应")
public class HomeworkSubmissionResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("提交ID")
    private Long submissionId;

    @ApiModelProperty("第几次尝试")
    private Integer attemptNumber;

    @ApiModelProperty("作业结构（仅开始作答时返回）")
    private HomeworkDetailVO homeworkStructure;
}













