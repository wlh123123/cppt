package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import javax.validation.Valid;
import java.util.List;

/**
 * 更新编目请求
 * 
 * @author airp
 */
@ApiModel("更新编目请求")
@Data
public class UpdateCatalogRequest {

    /**
     * 编目名称
     */
    @ApiModelProperty("编目名称")
    @NotBlank(message = "编目名称不能为空")
    @Size(max = 100, message = "编目名称长度不能超过100个字符")
    private String catalogName;

    /**
     * 编目描述
     */
    @ApiModelProperty("编目描述")
    @Size(max = 500, message = "编目描述长度不能超过500个字符")
    private String catalogDescription;

    /**
     * 排序字段
     */
    @ApiModelProperty("排序字段")
    private Integer sortOrder;

    /**
     * 属性列表
     */
    @ApiModelProperty("属性列表")
    @Valid
    private List<CreateCatalogRequest.AttributeData> attributes;
}