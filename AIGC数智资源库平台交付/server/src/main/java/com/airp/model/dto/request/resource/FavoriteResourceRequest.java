package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 收藏资源请求DTO
 * 支持单个和批量收藏/取消收藏
 * 
 * @author airp
 * @since 2025-10-18
 */
@ApiModel("收藏资源请求")
@Data
public class FavoriteResourceRequest {
    
    /**
     * 资源ID列表
     */
    @ApiModelProperty("资源ID列表")
    @NotEmpty(message = "资源ID列表不能为空")
    private List<Long> resourceIds;
    
    /**
     * 收藏状态：true=收藏，false=取消收藏
     */
    @ApiModelProperty("收藏状态：true=收藏，false=取消收藏")
    @NotNull(message = "收藏状态不能为空")
    private Boolean favorite;
    
    public FavoriteResourceRequest() {
    }
    
    public FavoriteResourceRequest(List<Long> resourceIds, Boolean favorite) {
        this.resourceIds = resourceIds;
        this.favorite = favorite;
    }
}














