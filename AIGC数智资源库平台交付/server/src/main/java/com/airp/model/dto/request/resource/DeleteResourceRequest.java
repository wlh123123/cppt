package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 删除资源请求DTO
 * 支持单个和批量删除
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("删除资源请求")
@Data
public class DeleteResourceRequest {
    
    /**
     * 资源ID列表
     */
    @ApiModelProperty("资源ID列表")
    @NotEmpty(message = "资源ID列表不能为空")
    private List<Long> resourceIds;
    
    public DeleteResourceRequest() {
    }
    
    public DeleteResourceRequest(List<Long> resourceIds) {
        this.resourceIds = resourceIds;
    }
}















