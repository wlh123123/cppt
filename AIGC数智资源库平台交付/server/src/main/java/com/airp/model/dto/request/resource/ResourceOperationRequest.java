package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 资源操作请求DTO（移动/复制）
 * 统一的资源操作接口，支持单个和批量操作
 * 支持同时操作文件和文件夹
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("资源操作请求")
@Data
public class ResourceOperationRequest {
    
    /**
     * 操作类型（必填）：move移动、copy复制、delete删除
     */
    @ApiModelProperty("操作类型（必填）：move移动、copy复制、delete删除")
    @NotNull(message = "操作类型不能为空")
    @Size(max = 20, message = "操作类型长度不能超过20个字符")
    private String action;
    
    /**
     * 资源列表（必填）：包含资源ID和类型，支持单个和批量，支持同时包含文件和文件夹
     */
    @ApiModelProperty("资源列表（必填）：包含资源ID和类型，支持单个和批量，支持同时包含文件和文件夹")
    @NotEmpty(message = "资源列表不能为空")
    @Valid
    private List<ResourceItem> resources;
    
    /**
     * 目标文件夹ID（删除操作时可不传）：移动/复制到的目标文件夹ID
     */
    @ApiModelProperty("目标文件夹ID（删除操作时可不传）：移动/复制到的目标文件夹ID")
    private Long targetFolderId;
    
    /**
     * 目标资源库ID（删除操作时可不传）：目标所在的资源库ID
     */
    @ApiModelProperty("目标资源库ID（删除操作时可不传）：目标所在的资源库ID")
    private Long targetLibraryId;
    
    /**
     * 源资源库ID（删除操作时可不传）：资源原所在的资源库ID
     */
    @ApiModelProperty("源资源库ID（删除操作时可不传）：资源原所在的资源库ID")
    private Long sourceLibraryId;
    
    /**
     * 资源项（ID + 类型）
     */
    @ApiModel("资源项")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResourceItem {
        
        /**
         * 资源ID（必填）：文件或文件夹的ID
         */
        @ApiModelProperty("资源ID（必填）：文件或文件夹的ID")
        @NotNull(message = "资源ID不能为空")
        private Long resourceId;
        
        /**
         * 资源类型（必填）：file文件、folder文件夹
         */
        @ApiModelProperty("资源类型（必填）：file文件、folder文件夹")
        @NotNull(message = "资源类型不能为空")
        @Size(max = 20, message = "资源类型长度不能超过20个字符")
        private String resourceType;
    }
}

