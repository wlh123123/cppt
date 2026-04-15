package com.airp.model.dto.request.upload;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 合并分片请求DTO
 * 
 * <p>资源类型：合并成功后创建资源记录，由定时任务异步上传OSS</p>
 * <p>非资源类型（如课程视频）：合并成功后立即同步上传OSS，返回OSS地址</p>
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("合并分片请求")
@Data
public class MergeChunksRequest {
    
    /**
     * 任务编码
     */
    @ApiModelProperty("任务编码")
    @NotBlank(message = "任务编码不能为空")
    private String taskCode;
    
    /**
     * 业务类型（resource=资源管理，course=课程视频）
     * 用于区分执行不同的合并后处理逻辑
     */
    @ApiModelProperty("业务类型（resource=资源管理，course=课程视频）")
    @NotBlank(message = "业务类型不能为空")
    private String businessType;
}


