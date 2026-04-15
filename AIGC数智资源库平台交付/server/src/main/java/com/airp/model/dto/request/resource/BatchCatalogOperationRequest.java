package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 批量编目操作请求
 * 用于资源详情页面的批量编目变更提交
 * 
 * @author airp
 */
@ApiModel("批量编目操作请求")
@Data
public class BatchCatalogOperationRequest {

    /**
     * 资源ID
     */
    @ApiModelProperty("资源ID")
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;

    /**
     * 新增的编目列表
     */
    @ApiModelProperty("新增的编目列表")
    @Valid
    private List<ResourceCatalogRequest> addedCatalogs;

    /**
     * 编辑的编目列表
     */
    @ApiModelProperty("编辑的编目列表")
    @Valid
    private List<ResourceCatalogRequest> editedCatalogs;

    /**
     * 删除的编目关联ID列表
     */
    @ApiModelProperty("删除的编目关联ID列表")
    private List<Long> deletedRelationIds;

    /**
     * 操作备注
     */
    @ApiModelProperty("操作备注")
    @Size(max = 500, message = "操作备注长度不能超过500个字符")
    private String remark;
}