package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 删除文件夹请求DTO
 * 支持单个和批量删除
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("删除文件夹请求")
@Data
public class DeleteFolderRequest {
    
    /**
     * 文件夹ID列表
     */
    @ApiModelProperty("文件夹ID列表")
    @NotEmpty(message = "文件夹ID列表不能为空")
    private List<Long> folderIds;
    
    public DeleteFolderRequest() {
    }
    
    public DeleteFolderRequest(List<Long> folderIds) {
        this.folderIds = folderIds;
    }
}















