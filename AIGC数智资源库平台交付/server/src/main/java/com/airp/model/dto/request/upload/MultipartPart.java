package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 分片信息（用于完成Multipart Upload）
 */
@ApiModel("分片信息")
@Data
public class MultipartPart implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "分片编号（从1开始）", required = true)
    @NotNull(message = "分片编号不能为空")
    @Min(value = 1, message = "分片编号必须大于0")
    private Integer partNumber;

    @ApiModelProperty(value = "分片ETag（上传分片后从响应头中获取）", required = true)
    @NotBlank(message = "分片ETag不能为空")
    private String etag;
}


