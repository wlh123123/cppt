package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 资源标签关联请求DTO
 * 用于批量操作资源标签关联
 * 
 * @author airp
 */
@ApiModel("资源标签关联请求")
@Data
public class ResourceTagRequest {
    
    /**
     * 资源ID
     */
    @ApiModelProperty("资源ID")
    @NotNull(message = "资源ID不能为空")
    private Long resourceId;
    
    /**
     * 要添加的标签ID列表
     */
    @ApiModelProperty("要添加的标签ID列表")
    private List<Long> addTagIds;
    
    /**
     * 要删除的关联ID列表
     */
    @ApiModelProperty("要删除的关联ID列表")
    private List<Long> deleteRelationIds;
    
    /**
     * 备注
     */
    @ApiModelProperty("备注")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;

    public ResourceTagRequest() {}

    public ResourceTagRequest(Long resourceId, List<Long> addTagIds, List<Long> deleteRelationIds, String remark) {
        this.resourceId = resourceId;
        this.addTagIds = addTagIds;
        this.deleteRelationIds = deleteRelationIds;
        this.remark = remark;
    }
}