package com.airp.model.dto.response.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * 分片预签名URL响应
 */
@ApiModel("分片预签名URL响应")
@Data
public class DirectOssMultipartChunkUrlResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("分片预签名上传URL")
    private String uploadUrl;

    @ApiModelProperty("HTTP方法（PUT）")
    private String httpMethod;

    @ApiModelProperty("请求头（如Content-Type等）")
    private Map<String, String> headers;

    @ApiModelProperty("分片在OSS中的临时路径（用于后续合并）")
    private String chunkPath;

    @ApiModelProperty("预签名URL过期时间（Unix时间戳，秒）")
    private Long expireTime;

    @ApiModelProperty("分片编号（从1开始，用于Multipart Upload）")
    private Integer partNumber;
}


