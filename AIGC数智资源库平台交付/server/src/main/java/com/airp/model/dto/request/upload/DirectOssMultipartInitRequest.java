package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.io.Serializable;

/**
 * 预签名URL分片上传初始化请求
 */
@ApiModel("预签名URL分片上传初始化请求")
@Data
public class DirectOssMultipartInitRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "文件名", required = true)
    @NotBlank(message = "文件名不能为空")
    private String fileName;

    @ApiModelProperty(value = "文件大小（字节）", required = true)
    @NotNull(message = "文件大小不能为空")
    @Positive(message = "文件大小必须大于0")
    private Long fileSize;

    @ApiModelProperty(value = "文件MIME类型", example = "application/octet-stream")
    private String contentType;

    @ApiModelProperty(value = "业务类型：resource/attachment/course", required = true)
    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    @ApiModelProperty(value = "业务ID（如资源库ID）")
    private Long businessId;

    @ApiModelProperty(value = "文件夹ID")
    private Long folderId;

    @ApiModelProperty(value = "分片大小（字节），默认5MB")
    private Long chunkSize;
}


