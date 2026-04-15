package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.Valid;
import java.io.Serializable;
import java.util.List;

/**
 * 完成分片上传请求
 */
@ApiModel("完成分片上传请求")
@Data
public class DirectOssMultipartCompleteRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "上传任务ID", required = true)
    @NotBlank(message = "上传任务ID不能为空")
    private String uploadId;

    @ApiModelProperty(value = "分片信息列表（包含partNumber和etag）", required = true)
    @NotNull(message = "分片信息列表不能为空")
    @Valid
    private List<MultipartPart> parts;

    /**
     * @deprecated 已废弃，不再使用流式合并方式。请使用 parts 字段提供分片信息（partNumber和etag）
     */
    @Deprecated
    @ApiModelProperty(value = "已上传的分片索引列表（已废弃，不再使用）", hidden = true)
    private List<Integer> uploadedChunks;

    @ApiModelProperty(value = "文件名（用于确认）")
    private String fileName;

    @ApiModelProperty(value = "文件大小（用于验证）")
    private Long fileSize;
}


