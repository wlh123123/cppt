package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * 作业创建请求
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("作业创建请求")
@Data
public class HomeworkCreateRequest {

    /**
     * 作业名称
     */
    @ApiModelProperty("作业名称")
    @NotBlank(message = "作业名称不能为空")
    @Size(max = 255, message = "作业名称长度不能超过255个字符")
    private String homeworkTitle;

    /**
     * 分组ID
     */
    @ApiModelProperty("分组ID")
    @NotNull(message = "分组ID不能为空")
    private Long categoryId;

    /**
     * 作业内容
     */
    @ApiModelProperty("作业内容")
    @Size(max = 5000, message = "作业内容长度不能超过5000个字符")
    private String homeworkContent;

    /**
     * 总分
     */
    @ApiModelProperty("总分")
    @NotNull(message = "总分不能为空")
    private BigDecimal totalScore;
}


















