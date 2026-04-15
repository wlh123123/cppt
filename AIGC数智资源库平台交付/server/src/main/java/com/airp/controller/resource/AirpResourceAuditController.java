package com.airp.controller.resource;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.model.dto.request.resource.UnifiedAuditRequest;
import com.airp.model.entity.resource.AirpResource;
import com.airp.service.biz.resource.AirpResourceServiceImpl;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import javax.validation.constraints.NotNull;
import javax.validation.Valid;
import org.springframework.validation.annotation.Validated;

/**
 * AirpResourceAuditController
 * 
 * <p>资源审核：待审查询、详情查看、通过/拒绝与批量审核。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "资源审核管理")
@RestController
@RequestMapping("/api/resource/audit")
@Validated
public class AirpResourceAuditController {
    
    @Autowired
    private AirpResourceServiceImpl airpResourceService;
    
    /**
     * 查询待审核资源列表。
     * 
     * @deprecated 此接口已废弃，请使用统一资源查询接口：
     *             GET /api/resource/resources?auditStatus=0 (待审核)
     *             GET /api/resource/resources?auditStatus=1,2 (已审核：通过或拒绝)
     *             统一接口支持分页、排序、多维度过滤等更强大的功能
     * 
     * @param airpResource 查询条件
     * @return 资源列表
     */
    @Deprecated
    @ApiOperation(value = "查询待审核资源列表", notes = "⚠️已废弃，请使用统一查询接口 GET /api/resource/resources?auditStatus=0")
    @GetMapping("/list")
    public ApiResponse<List<AirpResource>> list(AirpResource airpResource) {
        try {
            List<AirpResource> list = airpResourceService.selectPendingAuditResourceList(airpResource);
            return ApiResponse.success(list);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 查询资源详情。
     * @param resourceId 资源ID
     * @return 资源详情
     */
    @ApiOperation("查询资源详情")
    @GetMapping("/detail")
    public ApiResponse<AirpResource> getInfo(@RequestParam @NotNull(message = "资源ID不能为空") Long resourceId) {
        try {
            if (resourceId == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "资源ID不能为空");
            }
            AirpResource resource = airpResourceService.selectAirpResourceByResourceId(resourceId);
            return ApiResponse.success(resource);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 审核资源（新版，支持单个/批量，通过/拒绝）
     * @deprecated 已废弃，请使用统一资源操作接口 PUT /api/resource/resources/audit
     */
    @Deprecated
    @ApiOperation(value = "审核资源（支持单个/批量，通过/拒绝）", notes = "⚠️已废弃，请使用统一接口 PUT /api/resource/resources/audit")
    @PutMapping
    public ApiResponse<String> auditResources(@RequestBody @Valid UnifiedAuditRequest request) {
        try {
            String auditBy = String.valueOf(SecurityUtils.getUserId());
            String auditStatus = request.getAction().getStatusCode();
            
            // 转换为数组调用批量审核
            Long[] resourceIds = request.getResourceIds().toArray(new Long[0]);
            int result = airpResourceService.batchAuditResource(
                resourceIds, 
                auditStatus, 
                auditBy, 
                request.getRemark()
            );
            
            if (result > 0) {
                String actionDesc = request.getAction().getDescription();
                String message = "审核" + actionDesc + "成功，共处理 " + result + " 条记录";
                return ApiResponse.success(message);
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "审核失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "审核失败: " + e.getMessage());
        }
    }
    
}