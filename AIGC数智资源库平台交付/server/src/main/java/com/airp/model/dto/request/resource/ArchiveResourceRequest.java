package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 归档资源请求DTO
 * 支持单个和批量归档/取消归档
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("归档资源请求")
@Data
public class ArchiveResourceRequest {
    
    /**
     * 资源ID列表
     */
    @ApiModelProperty("资源ID列表")
    @NotEmpty(message = "资源ID列表不能为空")
    private List<Long> resourceIds;
    
    /**
     * 归档状态：true=归档，false=取消归档
     */
    @ApiModelProperty("归档状态：true=归档，false=取消归档")
    @NotNull(message = "归档状态不能为空")
    private Boolean archived;
    
    public ArchiveResourceRequest() {
    }
    
    public ArchiveResourceRequest(List<Long> resourceIds, Boolean archived) {
        this.resourceIds = resourceIds;
        this.archived = archived;
    }
}















