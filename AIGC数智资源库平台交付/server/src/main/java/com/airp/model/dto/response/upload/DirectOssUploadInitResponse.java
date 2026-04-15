package com.airp.model.dto.response.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * 前端直传 OSS 初始化响应
 *
 * <p>返回给前端用于直传 OSS 的预签名 URL 及相关元数据。</p>
 */
@ApiModel("前端直传OSS初始化响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DirectOssUploadInitResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 上传模式：simple=单次直传，multipart=分片直传（当前仅支持simple）
     */
    @ApiModelProperty(value = "上传模式：simple=单次直传，multipart=分片直传（当前仅支持simple）")
    private String uploadMode;

    /**
     * 预签名上传URL
     */
    @ApiModelProperty(value = "预签名上传URL")
    private String uploadUrl;

    /**
     * HTTP 方法，通常为 PUT
     */
    @ApiModelProperty(value = "HTTP方法，通常为PUT")
    private String httpMethod;

    /**
     * 上传时前端需要携带的 HTTP 头（如 Content-Type）
     */
    @ApiModelProperty(value = "上传时需要携带的HTTP头信息")
    private Map<String, String> headers;

    /**
     * OSS 对象存储路径（相对路径），例如：common/course/01/abc123/xxx.png
     */
    @ApiModelProperty(value = "OSS对象存储路径（相对路径）")
    private String storagePath;

    /**
     * 存储ID（用于落库）
     */
    @ApiModelProperty(value = "存储ID（用于后端落库字段）")
    private String storageId;

    /**
     * 实际保存到 OSS 的文件名
     */
    @ApiModelProperty(value = "实际保存到OSS的文件名")
    private String fileName;

    /**
     * 文件大小（字节）
     */
    @ApiModelProperty(value = "文件大小（字节）")
    private Long fileSize;

    /**
     * 预签名URL过期时间戳（秒级，Unix时间）
     */
    @ApiModelProperty(value = "预签名URL过期时间戳（秒级，Unix时间）")
    private Long expireTime;

    /**
     * 上传任务ID（便于前端后续回调或关联业务，当前为简单实现预留）
     */
    @ApiModelProperty(value = "上传任务ID（可选，当前为简单实现预留）")
    private String uploadId;
}


