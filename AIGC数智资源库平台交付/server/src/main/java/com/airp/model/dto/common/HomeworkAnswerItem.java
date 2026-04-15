package com.airp.model.dto.common;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * HomeworkAnswerItem
 *
 * <p>题目作答记录（questionId + parentId + timeUsed + answer结构）。</p>
 */
@Data
@ApiModel("题目作答记录")
public class HomeworkAnswerItem implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "题目ID", required = true)
    @NotNull(message = "questionId不能为空")
    private Long questionId;

    @ApiModelProperty("材料题父题ID，非材料题可为0或不传")
    private Long parentQuestionId;

    @ApiModelProperty("本题作答耗时（秒）")
    private Integer timeUsed;

    @ApiModelProperty("作答内容")
    @Valid
    private HomeworkAnswerNode answer;
}

