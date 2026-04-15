package com.airp.model.dto.request.evaluate;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 分组创建请求
 *
 * @author airp
 * @date 2025-10-26
 */
@ApiModel("分组创建请求")
@Data
public class CategoryCreateRequest {

    /**
     * 分组名称
     */
    @ApiModelProperty("分组名称")
    @NotBlank(message = "分组名称不能为空")
    @Size(max = 50, message = "分组名称长度不能超过50个字符")
    private String categoryName;

    /**
     * 父分组ID
     */
    @ApiModelProperty("父分组ID")
    private Long parentId;
}


















