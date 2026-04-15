package com.airp.model.dto.request.config;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * ConfigEntryRequest
 *
 * <p>配置项更新请求单元。</p>
 */
@Data
@ApiModel("配置项更新请求")
public class ConfigEntryRequest {

    @ApiModelProperty(value = "配置项标识", required = true)
    @NotBlank(message = "配置项标识不能为空")
    private String configKey;

    @ApiModelProperty(value = "配置内容（JSON 字符串）", required = true)
    @NotBlank(message = "配置内容不能为空")
    private String configContent;

    @ApiModelProperty("备注信息")
    private String remark;

    @ApiModelProperty("删除标志：0=存在，2=删除")
    private String delFlag;
}







































