package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 断点续传检查请求DTO
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("断点续传检查请求")
@Data
public class UploadCheckRequest {
    
    /**
     * 文件名
     */
    @ApiModelProperty("文件名")
    @NotBlank(message = "文件名不能为空")
    private String fileName;
    
    /**
     * 文件大小
     */
    @ApiModelProperty("文件大小")
    @NotNull(message = "文件大小不能为空")
    @Min(value = 1, message = "文件大小必须大于0")
    private Long fileSize;
    
    /**
     * 业务类型：resource=资源管理，course=课程视频，attachment=附件
     */
    @ApiModelProperty("业务类型：resource=资源管理，course=课程视频，attachment=附件")
    @NotBlank(message = "业务类型不能为空")
    private String businessType;
    
    /**
     * 资源库ID或课程ID（可选）
     */
    @ApiModelProperty("资源库ID或课程ID（可选）")
    private Long businessId;
    
    /**
     * 文件夹ID（可选）
     */
    @ApiModelProperty("文件夹ID（可选）")
    private Long folderId;
    
    public UploadCheckRequest() {
    }
    
    public UploadCheckRequest(String fileName, Long fileSize, String businessType, Long businessId, Long folderId) {
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.businessType = businessType;
        this.businessId = businessId;
        this.folderId = folderId;
    }
}




