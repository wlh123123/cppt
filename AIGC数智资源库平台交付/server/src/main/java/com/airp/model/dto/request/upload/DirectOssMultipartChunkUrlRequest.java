package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import java.io.Serializable;

/**
 * 获取分片预签名URL请求
 */
@ApiModel("获取分片预签名URL请求")
@Data
public class DirectOssMultipartChunkUrlRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "上传任务ID", required = true)
    @NotBlank(message = "上传任务ID不能为空")
    private String uploadId;

    @ApiModelProperty(value = "分片索引（从0开始）", required = true)
    @NotNull(message = "分片索引不能为空")
    @Min(value = 0, message = "分片索引必须大于等于0")
    private Integer chunkIndex;
}


