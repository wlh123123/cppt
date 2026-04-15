package com.airp.model.dto.response.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 完成分片上传响应
 */
@ApiModel("完成分片上传响应")
@Data
public class DirectOssMultipartCompleteResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("最终文件存储路径")
    private String storagePath;

    @ApiModelProperty("存储ID")
    private String storageId;

    @ApiModelProperty("文件访问URL")
    private String fileUrl;

    @ApiModelProperty("合并是否成功")
    private Boolean success;

    @ApiModelProperty("消息")
    private String message;
}


