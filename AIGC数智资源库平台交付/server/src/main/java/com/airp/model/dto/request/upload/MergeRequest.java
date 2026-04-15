package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 合并分片请求DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("合并分片请求")
@Data
public class MergeRequest {
    
    /**
     * 文件名
     */
    @ApiModelProperty("文件名")
    @NotBlank(message = "文件名不能为空")
    private String fileName;
    
    /**
     * 分片数量
     */
    @ApiModelProperty("分片数量")
    @NotNull(message = "分片数量不能为空")
    @Min(value = 1, message = "分片数量必须大于0")
    private Integer chunkCount;
    
    /**
     * 资源库ID
     */
    @ApiModelProperty("资源库ID")
    @NotNull(message = "资源库ID不能为空")
    private Long libraryId;
    
    /**
     * 文件夹ID
     */
    @ApiModelProperty("文件夹ID")
    private Long folderId;
    
    /**
     * 文件大小
     */
    @ApiModelProperty("文件大小")
    @NotNull(message = "文件大小不能为空")
    @Min(value = 1, message = "文件大小必须大于0")
    private Long fileSize;
    
    public MergeRequest() {
    }
    
    public MergeRequest(String fileName, Integer chunkCount, Long libraryId, Long folderId, Long fileSize) {
        this.fileName = fileName;
        this.chunkCount = chunkCount;
        this.libraryId = libraryId;
        this.folderId = folderId;
        this.fileSize = fileSize;
    }
}

