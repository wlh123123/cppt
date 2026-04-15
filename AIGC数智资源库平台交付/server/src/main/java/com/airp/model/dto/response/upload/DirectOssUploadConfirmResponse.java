package com.airp.model.dto.response.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 前端直传 OSS 完成后的响应
 */
@ApiModel("前端直传OSS确认响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectOssUploadConfirmResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("业务类型")
    private String businessType;

    @ApiModelProperty("业务记录ID（资源ID/附件ID/课程ID）")
    private Long recordId;

    @ApiModelProperty("文件访问URL（预签名或直链）")
    private String fileUrl;

    @ApiModelProperty("OSS存储路径")
    private String storagePath;

    @ApiModelProperty("存储ID")
    private String storageId;

    @ApiModelProperty("附加提示信息")
    private String message;
}



