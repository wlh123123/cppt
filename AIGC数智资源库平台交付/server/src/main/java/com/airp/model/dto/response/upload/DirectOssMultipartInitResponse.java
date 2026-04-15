package com.airp.model.dto.response.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 预签名URL分片上传初始化响应
 */
@ApiModel("预签名URL分片上传初始化响应")
@Data
public class DirectOssMultipartInitResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("上传任务ID（用于后续获取分片URL和完成上传）")
    private String uploadId;

    @ApiModelProperty("存储路径（最终文件在OSS中的路径）")
    private String storagePath;

    @ApiModelProperty("存储ID")
    private String storageId;

    @ApiModelProperty("总分片数")
    private Integer totalChunks;

    @ApiModelProperty("分片大小（字节）")
    private Long chunkSize;

    @ApiModelProperty("预签名URL有效期（秒）")
    private Long expirySeconds;
}


