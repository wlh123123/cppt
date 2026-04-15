package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 作业批量移动/复制请求
 *
 * @author airp
 */
@ApiModel("作业批量移动/复制请求")
@Data
public class HomeworkCopyRequest {

    /**
     * 作业ID数组
     */
    @ApiModelProperty("作业ID数组")
    @NotEmpty(message = "作业ID数组不能为空")
    private List<Long> homeworkIds;

    /**
     * 目标分组ID
     */
    @ApiModelProperty("目标分组ID")
    @NotNull(message = "目标分组ID不能为空")
    private Long targetCategoryId;

    /**
     * 操作类型：move=移动，copy=复制。不传默认为copy
     */
    @ApiModelProperty("操作类型：move=移动，copy=复制。不传默认为copy")
    @Size(max = 20, message = "操作类型长度不能超过20个字符")
    private String action;
}







