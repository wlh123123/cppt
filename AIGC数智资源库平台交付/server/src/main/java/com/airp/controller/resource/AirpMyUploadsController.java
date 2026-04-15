package com.airp.controller.resource;

import java.util.HashMap;
import java.util.Map;

import com.airp.service.biz.resource.AirpMyUploadsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;

/**
 * AirpMyUploadsController
 * 
 * <p>我的上传：当前用户维度的资源列表查询、待审/已审筛选与重新提交审核。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "我的上传管理")
@RestController
@RequestMapping("/api/resource/my-uploads")
@Validated
public class AirpMyUploadsController
{
    @Autowired
    private AirpMyUploadsServiceImpl airpMyUploadsService;

    /**
     * 获取我的上传文件列表。
     * @param page 页码
     * @param pageSize 页大小
     * @param keyword 搜索关键词
     * @param auditStatus 审核状态筛选
     * @return 分页数据
     */
    @ApiOperation("获取我的上传文件列表")
    @GetMapping
    public ApiResponse<Object> getMyUploads(
        @ApiParam("页码") @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
        @ApiParam("页大小") @RequestParam(defaultValue = "10") @Min(value = 1, message = "页大小必须大于0") @Max(value = 100, message = "页大小不能超过100") Integer pageSize,
        @ApiParam("关键词") @RequestParam(required = false) @Size(max = 100, message = "关键词长度不能超过100个字符") String keyword,
        @ApiParam("审核状态") @RequestParam(required = false) String auditStatus
    ) {
        try {
            String currentUser = SecurityUtils.getUsername();
            Map<String, Object> params = new HashMap<>();
            params.put("page", page);
            params.put("pageSize", pageSize);
            params.put("keyword", keyword);
            params.put("auditStatus", auditStatus);
            params.put("createBy", currentUser);
            
            Map<String, Object> result = airpMyUploadsService.selectMyUploads(params);
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败: " + e.getMessage());
        }
    }

    /**
     * 获取待审核的上传文件。
     * @param page 页码
     * @param pageSize 页大小
     * @param keyword 搜索关键词
     * @return 分页数据
     */
    @ApiOperation("获取待审核的上传文件")
    @GetMapping("/pending")
    public ApiResponse<Object> getPendingUploads(
        @ApiParam("页码") @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
        @ApiParam("页大小") @RequestParam(defaultValue = "10") @Min(value = 1, message = "页大小必须大于0") @Max(value = 100, message = "页大小不能超过100") Integer pageSize,
        @ApiParam("关键词") @RequestParam(required = false) @Size(max = 100, message = "关键词长度不能超过100个字符") String keyword
    ) {
        try {
            // 获取当前用户ID
            String currentUserId = String.valueOf(SecurityUtils.getUserId());
            
            Map<String, Object> params = new HashMap<>();
            params.put("pageNum", page);
            params.put("pageSize", pageSize);
            params.put("keyword", keyword);
            params.put("createBy", currentUserId);
            params.put("pendingOnly", true);
            
            Map<String, Object> result = airpMyUploadsService.selectMyUploadsList(params);
            return ApiResponse.success(result, "查询待审核文件成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询待审核文件失败：" + e.getMessage());
        }
    }

    /**
     * 获取已审批的上传文件。
     * @param page 页码
     * @param pageSize 页大小
     * @param keyword 搜索关键词
     * @return 分页数据
     */
    @ApiOperation("获取已审批的上传文件")
    @GetMapping("/approved")
    public ApiResponse<Object> getApprovedUploads(
        @ApiParam("页码") @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
        @ApiParam("页大小") @RequestParam(defaultValue = "10") @Min(value = 1, message = "页大小必须大于0") @Max(value = 100, message = "页大小不能超过100") Integer pageSize,
        @ApiParam("关键词") @RequestParam(required = false) @Size(max = 100, message = "关键词长度不能超过100个字符") String keyword
    ) {
        try {
            // 获取当前用户ID
            String currentUserId = SecurityUtils.getUsername();
            
            Map<String, Object> params = new HashMap<>();
            params.put("pageNum", page);
            params.put("pageSize", pageSize);
            params.put("keyword", keyword);
            params.put("createBy", currentUserId);
            params.put("approvedOnly", true);
            
            Map<String, Object> result = airpMyUploadsService.selectMyUploadsList(params);
            return ApiResponse.success(result, "查询已审批文件成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询已审批文件失败：" + e.getMessage());
        }
    }



    /**
     * 重新提交审核。
     * @param resourceId 资源ID
     * @return 操作结果
     */
    @ApiOperation("重新提交审核")
    @PutMapping("/{resourceId}/resubmit")
    public ApiResponse<Void> resubmitForApproval(@ApiParam("资源ID") @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId) {
        try {
            boolean success = airpMyUploadsService.resubmitForApproval(resourceId);
            
            if (success) {
                return ApiResponse.success("重新提交审核成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "重新提交失败，请检查文件状态");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "重新提交失败：" + e.getMessage());
        }
    }


}