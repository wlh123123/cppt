package com.airp.model.dto.response.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 附件预签名URL视图对象
 * 
 * <p>用于返回附件的OSS预签名URL及相关信息</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/20
 */
@ApiModel("附件预签名URL视图对象")
@Data
public class AttachmentPresignedUrlVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * OSS预签名URL
     */
    @ApiModelProperty("OSS预签名URL")
    private String url;
    
    /**
     * 文件名
     */
    @ApiModelProperty("文件名")
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    @ApiModelProperty("文件大小（字节）")
    private String fileSize;
    
    /**
     * 文件Content-Type
     */
    @ApiModelProperty("文件Content-Type")
    private String contentType;
}

















