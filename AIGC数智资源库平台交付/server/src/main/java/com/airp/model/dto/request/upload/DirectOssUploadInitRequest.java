package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 前端直传 OSS 初始化请求
 *
 * <p>用于在上传前向后端申请预签名 URL，以及确定文件在 OSS 中的存储路径等信息。</p>
 *
 * <p>后续如果要支持 OSS 端分片上传，可以在本 DTO 基础上扩展相关参数（如是否强制分片、期望分片大小等）。</p>
 */
@ApiModel("前端直传OSS初始化请求")
@Data
public class DirectOssUploadInitRequest {

    /**
     * 原始文件名
     */
    @ApiModelProperty(value = "原始文件名", required = true)
    @NotBlank(message = "文件名不能为空")
    private String fileName;

    /**
     * 文件大小（字节）
     */
    @ApiModelProperty(value = "文件大小（字节）", required = true)
    @NotNull(message = "文件大小不能为空")
    @Min(value = 1, message = "文件大小必须大于0")
    private Long fileSize;

    /**
     * 文件 MIME 类型，例如：image/png、video/mp4
     */
    @ApiModelProperty(value = "文件MIME类型", example = "image/png")
    private String contentType;

    /**
     * 业务类型：resource=资源文件，attachment=附件，course=课程相关，common=通用文件 等
     */
    @ApiModelProperty(value = "业务类型：resource=资源文件，attachment=附件，course=课程相关，common=通用文件 等", required = true)
    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    /**
     * 业务ID：如资源库ID、课程ID等（可选）
     */
    @ApiModelProperty("业务ID，如资源库ID、课程ID等（可选）")
    private Long businessId;

    /**
     * 文件夹ID（仅对资源库/附件等层级结构生效，可选）
     */
    @ApiModelProperty("文件夹ID（可选）")
    private Long folderId;

    /**
     * 资源库类型（仅 resource / attachment 等资源库相关业务使用，可选）
     * <p>例如：courseResource、questionBank 等，供存储路径生成使用。</p>
     */
    @ApiModelProperty("资源库类型（可选，仅资源库相关业务使用）")
    private String resourceLibraryType;

    /**
     * 是否期望使用 OSS 分片上传（仅做能力协商，当前实现仅返回单个预签名URL）
     *
     * <p>后续如果要支持前端直传到 OSS 的分片上传，可以基于该字段做扩展。</p>
     */
    @ApiModelProperty("是否期望使用OSS分片上传（可选，当前实现未开启分片直传，仅做能力预留）")
    private Boolean preferMultipart;
}



