package com.airp.model.dto.request.evaluate;

import com.airp.model.dto.common.HomeworkAnswerItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * HomeworkSubmissionRequest
 *
 * <p>学习端“学习提交答题”接口的统一请求体。</p>
 */
@Data
@ApiModel("学习端提交作答请求")
public class HomeworkSubmissionRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "课程ID", required = true)
    @NotNull(message = "courseId不能为空")
    private Long courseId;

    @ApiModelProperty(value = "所属课程目录ID", required = true)
    @NotNull(message = "catalogId不能为空")
    private Long catalogId;

    @ApiModelProperty("提交ID，开始作答时无需传，isFinalSubmit=true 时必传")
    private Long submissionId;

    @ApiModelProperty("是否最终提交，默认false")
    private Boolean isFinalSubmit = Boolean.FALSE;

    @ApiModelProperty("答题数组，仅需上报发生变化的题目")
    @Valid
    private List<HomeworkAnswerItem> answers;
}
