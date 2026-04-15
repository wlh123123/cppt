package com.airp.model.dto.response.config;

import com.airp.model.dto.response.common.BaseResponseVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ConfigItemVO
 *
 * <p>配置项视图对象。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("配置项信息")
public class ConfigItemVO extends BaseResponseVO {

    @ApiModelProperty("配置项标识")
    private String configKey;

    @ApiModelProperty("配置内容（JSON 字符串）")
    private String configContent;

    @ApiModelProperty("备注信息")
    private String remark;

    @ApiModelProperty("删除标志")
    private String delFlag;
}







































