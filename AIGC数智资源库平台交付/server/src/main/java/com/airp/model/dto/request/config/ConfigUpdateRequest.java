package com.airp.model.dto.request.config;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * ConfigUpdateRequest
 *
 * <p>配置批量更新请求。</p>
 */
@Data
@ApiModel("配置批量更新请求")
public class ConfigUpdateRequest {

    @ApiModelProperty(value = "配置项集合", required = true)
    @NotEmpty(message = "配置项列表不能为空")
    @Valid
    private List<ConfigEntryRequest> items;
}







































