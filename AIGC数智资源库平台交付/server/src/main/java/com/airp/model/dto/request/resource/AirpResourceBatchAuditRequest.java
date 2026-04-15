package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 批量资源审核请求DTO
 * 
 * @author airp
 * @date 2025-01-16
 */
@ApiModel("批量资源审核请求")
@Data
public class AirpResourceBatchAuditRequest {
    
    /**
     * 资源ID列表
     */
    @ApiModelProperty("资源ID列表")
    private Long[] resourceIds;
    
    /**
     * 审核状态（1通过 2拒绝）
     */
    @ApiModelProperty("审核状态（1通过 2拒绝）")
    @Size(max = 1, message = "审核状态长度不能超过1个字符")
    private String auditStatus;
    
    /**
     * 审核备注
     */
    @ApiModelProperty("审核备注")
    @Size(max = 500, message = "审核备注长度不能超过500个字符")
    private String auditRemark;
}