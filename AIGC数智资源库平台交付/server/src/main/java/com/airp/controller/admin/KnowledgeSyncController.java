package com.airp.controller.admin;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.service.knowledge.FileDownloadService;
import com.airp.service.knowledge.KnowledgeSyncService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * KnowledgeSyncController
 * 
 * <p>知识库同步管理接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
@RestController
@RequestMapping("/api/admin/knowledge-sync")
@Api(tags = "知识库同步管理")
public class KnowledgeSyncController {
    
    private static final Logger logger = LoggerFactory.getLogger(KnowledgeSyncController.class);
    
    @Autowired
    private KnowledgeSyncService syncService;
    
    @Autowired
    private FileDownloadService downloadService;
    
    /**
     * 手动触发批量同步任务
     */
    @PostMapping("/start")
    @ApiOperation("手动触发批量同步")
    public ApiResponse<String> startBatchSync() {
        try {
            logger.info("收到手动触发批量同步请求");
            
            // 异步执行同步任务
            syncService.executeBatchSync();
            
            return ApiResponse.success("同步任务已启动", "任务已提交，正在后台执行");
            
        } catch (Exception e) {
            logger.error("启动同步任务失败: " + e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "启动同步任务失败: " + e.getMessage());
        }
    }
    
    /**
     * 同步指定的资源
     */
    @PostMapping("/sync-resources")
    @ApiOperation("同步指定资源")
    public ApiResponse<String> syncSpecificResources(
            @ApiParam("资源ID列表") @RequestBody List<Long> resourceIds) {
        try {
            logger.info("收到同步指定资源请求 - 资源数量: " + resourceIds.size());
            
            if (resourceIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "资源ID列表不能为空");
            }
            
            // 异步执行同步任务
            syncService.syncSpecificResources(resourceIds);
            
            return ApiResponse.success("同步任务已启动", "正在同步 " + resourceIds.size() + " 个资源");
            
        } catch (Exception e) {
            logger.error("同步指定资源失败: " + e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "同步失败: " + e.getMessage());
        }
    }
    
    /**
     * 查询同步进度
     */
    @GetMapping("/progress")
    @ApiOperation("查询同步进度")
    public ApiResponse<Map<String, Object>> getProgress() {
        try {
            KnowledgeSyncService.SyncProgress progress = syncService.getCurrentProgress();
            
            Map<String, Object> result = new HashMap<>();
            result.put("total", progress.getTotal());
            result.put("success", progress.getSuccess());
            result.put("failed", progress.getFailed());
            result.put("processing", progress.getProcessing());
            
            // 计算进度百分比
            int total = progress.getTotal();
            if (total > 0) {
                int completed = progress.getSuccess() + progress.getFailed();
                double percentage = (completed * 100.0) / total;
                result.put("percentage", Math.round(percentage * 100.0) / 100.0);
            } else {
                result.put("percentage", 0.0);
            }
            
            return ApiResponse.success(result, "查询成功");
            
        } catch (Exception e) {
            logger.error("查询同步进度失败: " + e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 重置资源同步状态（用于重试）
     */
    @PostMapping("/reset/{resourceId}")
    @ApiOperation("重置资源同步状态")
    public ApiResponse<Void> resetSyncStatus(
            @ApiParam("资源ID") @PathVariable Long resourceId) {
        try {
            logger.info("收到重置同步状态请求 - 资源ID: " + resourceId);
            
            syncService.resetSyncStatus(resourceId);
            
            return ApiResponse.success("重置成功");
            
        } catch (Exception e) {
            logger.error("重置同步状态失败 - 资源ID: " + resourceId + ", 错误: " + e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "重置失败: " + e.getMessage());
        }
    }
    
    /**
     * 批量重置失败资源的同步状态
     */
    @PostMapping("/reset-failed")
    @ApiOperation("批量重置失败资源")
    public ApiResponse<String> resetFailedResources(
            @ApiParam("资源ID列表") @RequestBody List<Long> resourceIds) {
        try {
            logger.info("收到批量重置请求 - 资源数量: " + resourceIds.size());
            
            if (resourceIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "资源ID列表不能为空");
            }
            
            resourceIds.forEach(syncService::resetSyncStatus);
            
            return ApiResponse.success("批量重置成功", "已重置 " + resourceIds.size() + " 个资源");
            
        } catch (Exception e) {
            logger.error("批量重置失败: " + e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量重置失败: " + e.getMessage());
        }
    }
    
    /**
     * 清理所有临时文件
     */
    @PostMapping("/clean-temp-files")
    @ApiOperation("清理临时文件")
    public ApiResponse<Void> cleanTempFiles() {
        try {
            logger.info("收到清理临时文件请求");
            
            downloadService.cleanAllTempFiles();
            
            return ApiResponse.success("清理成功");
            
        } catch (Exception e) {
            logger.error("清理临时文件失败: " + e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "清理失败: " + e.getMessage());
        }
    }
}

