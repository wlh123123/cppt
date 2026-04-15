package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 前端直传 OSS 完成后，通知后端写入业务表的请求
 *
 * <p>前端在成功 PUT 到 OSS 之后，调用该接口将文件信息落库。</p>
 */
@ApiModel("前端直传OSS确认请求")
@Data
public class DirectOssUploadConfirmRequest {

    @ApiModelProperty(value = "业务类型：resource/attachment/course/common 等", required = true)
    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    @ApiModelProperty(value = "文件原始名称", required = true)
    @NotBlank(message = "文件名不能为空")
    private String fileName;

    @ApiModelProperty(value = "用于展示的资源名称（可选，不填则使用文件名）")
    private String resourceName;

    @ApiModelProperty(value = "文件大小（字节）", required = true)
    @NotNull(message = "文件大小不能为空")
    @Min(value = 1, message = "文件大小必须大于0")
    private Long fileSize;

    @ApiModelProperty(value = "文件内容类型（Content-Type）")
    private String contentType;

    @ApiModelProperty(value = "OSS存储路径（对象Key）", required = true)
    @NotBlank(message = "存储路径不能为空")
    private String storagePath;

    @ApiModelProperty(value = "存储ID（初始化接口返回）", required = true)
    @NotBlank(message = "storageId不能为空")
    private String storageId;

    @ApiModelProperty(value = "业务ID，例如资源库ID、课程ID等（部分业务必填）")
    private Long businessId;

    @ApiModelProperty(value = "文件夹ID（资源上传使用）")
    private Long folderId;

    @ApiModelProperty(value = "业务子类型/编码（附件业务使用，可选）")
    private String bizCode;

    @ApiModelProperty(value = "课程媒体字段：cover=封面，video=宣传视频", example = "cover")
    private String courseField;

    @ApiModelProperty(value = "上传任务ID或客户端唯一标识（可选）")
    private String uploadId;
}



