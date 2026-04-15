package com.airp.model.dto.request.resource;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 统一审核请求DTO
 * 支持单个和批量审核，支持通过和拒绝
 * 
 * @author airp
 * @since 2025-01-18
 */
@ApiModel("统一审核请求")
@Data
public class UnifiedAuditRequest {
    
    /**
     * 资源ID列表
     */
    @ApiModelProperty("资源ID列表")
    @NotEmpty(message = "资源ID列表不能为空")
    private List<Long> resourceIds;
    
    /**
     * 审核操作：APPROVE(通过) 或 REJECT(拒绝)
     */
    @ApiModelProperty("审核操作：APPROVE(通过) 或 REJECT(拒绝)")
    @NotNull(message = "审核操作不能为空")
    private AuditAction action;
    
    /**
     * 审核备注
     */
    @ApiModelProperty("审核备注")
    @Size(max = 500, message = "审核备注不能超过500个字符")
    private String remark;
    
    public UnifiedAuditRequest() {
    }
    
    public UnifiedAuditRequest(List<Long> resourceIds, AuditAction action, String remark) {
        this.resourceIds = resourceIds;
        this.action = action;
        this.remark = remark;
    }
    
    /**
     * 审核操作枚举
     */
    public enum AuditAction {
        APPROVE("通过", "1"),
        REJECT("拒绝", "2");
        
        private String description;
        private String statusCode;
        
        AuditAction(String description, String statusCode) {
            this.description = description;
            this.statusCode = statusCode;
        }
        
        public String getDescription() {
            return description;
        }
        
        public String getStatusCode() {
            return statusCode;
        }
    }
}






