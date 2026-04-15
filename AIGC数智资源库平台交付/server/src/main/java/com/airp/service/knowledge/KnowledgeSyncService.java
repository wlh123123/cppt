package com.airp.service.knowledge;

import cn.hutool.json.JSONObject;
import com.airp.config.KnowledgeBaseConfig;
import com.airp.config.KnowledgeSyncConfig;
import com.airp.mapper.AirpResourceMapper;
import com.airp.model.entity.resource.AirpResource;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * KnowledgeSyncService
 * 
 * <p>知识库同步核心服务，负责资源文件同步到知识库的整个流程编排</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
@Service
public class KnowledgeSyncService {
    
    private static final Logger logger = LoggerFactory.getLogger(KnowledgeSyncService.class);
    
    @Autowired
    private AirpResourceMapper resourceMapper;
    
    @Autowired
    private FileDownloadService downloadService;
    
    @Autowired
    private KnowledgeBaseService knowledgeBaseService;
    
    @Autowired
    private KnowledgeSyncConfig syncConfig;
    
    @Autowired
    private KnowledgeBaseConfig knowledgeBaseConfig;
    
    /**
     * 同步进度跟踪器
     */
    public static class SyncProgress {
        private final AtomicInteger total = new AtomicInteger(0);
        private final AtomicInteger success = new AtomicInteger(0);
        private final AtomicInteger failed = new AtomicInteger(0);
        private final AtomicInteger processing = new AtomicInteger(0);
        
        public void setTotal(int count) {
            total.set(count);
        }
        
        public void incrementSuccess() {
            success.incrementAndGet();
            processing.decrementAndGet();
        }
        
        public void incrementFailed() {
            failed.incrementAndGet();
            processing.decrementAndGet();
        }
        
        public void incrementProcessing() {
            processing.incrementAndGet();
        }
        
        public int getTotal() {
            return total.get();
        }
        
        public int getSuccess() {
            return success.get();
        }
        
        public int getFailed() {
            return failed.get();
        }
        
        public int getProcessing() {
            return processing.get();
        }
        
        @Override
        public String toString() {
            return String.format("总数: %d, 成功: %d, 失败: %d, 处理中: %d", 
                    total.get(), success.get(), failed.get(), processing.get());
        }
    }
    
    private SyncProgress currentProgress = new SyncProgress();
    
    /**
     * 执行批量同步任务
     * 
     * @return 同步进度
     */
    @Async("knowledgeSyncExecutor")
    public CompletableFuture<SyncProgress> executeBatchSync() {
        logger.info("开始执行知识库批量同步任务");
        currentProgress = new SyncProgress();
        
        try {
            // 1. 查询待同步资源
            List<AirpResource> resources = getPendingSyncResources();
            currentProgress.setTotal(resources.size());
            
            if (resources.isEmpty()) {
                logger.info("没有需要同步的资源");
                return CompletableFuture.completedFuture(currentProgress);
            }
            
            logger.info("查询到待同步资源数量: " + resources.size());
            
            // 2. 批量处理
            resources.forEach(resource -> {
                try {
                    currentProgress.incrementProcessing();
                    syncSingleResource(resource);
                } catch (Exception e) {
                    logger.error("同步资源失败 - 资源ID: " + resource.getResourceId() + ", 错误: " + e.getMessage(), e);
                    currentProgress.incrementFailed();
                }
            });
            
            logger.info("知识库批量同步任务完成 - " + currentProgress);
            
        } catch (Exception e) {
            logger.error("批量同步任务执行失败: " + e.getMessage(), e);
        }
        
        return CompletableFuture.completedFuture(currentProgress);
    }
    
    /**
     * 同步指定的资源列表
     * 
     * @param resourceIds 资源ID列表
     * @return 同步进度
     */
    @Async("knowledgeSyncExecutor")
    public CompletableFuture<SyncProgress> syncSpecificResources(List<Long> resourceIds) {
        logger.info("开始同步指定资源列表 - 数量: " + resourceIds.size());
        currentProgress = new SyncProgress();
        currentProgress.setTotal(resourceIds.size());
        
        try {
            List<AirpResource> resources = resourceIds.stream()
                    .map(resourceMapper::selectById)
                    .filter(resource -> resource != null)
                    .collect(Collectors.toList());
            
            resources.forEach(resource -> {
                try {
                    currentProgress.incrementProcessing();
                    syncSingleResource(resource);
                } catch (Exception e) {
                    logger.error("同步资源失败 - 资源ID: " + resource.getResourceId() + ", 错误: " + e.getMessage(), e);
                    currentProgress.incrementFailed();
                }
            });
            
            logger.info("指定资源同步完成 - " + currentProgress);
            
        } catch (Exception e) {
            logger.error("同步指定资源失败: " + e.getMessage(), e);
        }
        
        return CompletableFuture.completedFuture(currentProgress);
    }
    
    /**
     * 同步单个资源
     * 
     * @param resource 资源信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncSingleResource(AirpResource resource) {
        File tempFile = null;
        
        try {
            logger.info("========== 开始同步资源 ==========");
            logger.info("资源ID: {}", resource.getResourceId());
            logger.info("文件名: {}", resource.getOriginalFileName());
            logger.info("文件类型: {}", resource.getFileType());
            logger.info("文件大小: {} bytes", resource.getFileSize());
            
            // 1. 更新状态为同步中
            logger.info("步骤1: 更新状态为同步中...");
            updateSyncStatus(resource.getResourceId(), 1, null, null);
            
            // 2. 从对象存储下载文件
            logger.info("步骤2: 从对象存储下载文件...");
            tempFile = downloadService.downloadResourceFile(resource);
            if (tempFile == null) {
                throw new RuntimeException("文件下载失败：无法从对象存储下载文件");
            }
            logger.info("文件下载成功，临时文件路径: {}", tempFile.getAbsolutePath());
            
            // 3. 上传到知识库
            logger.info("步骤3: 上传文件到知识库...");
            JSONObject uploadResult = knowledgeBaseService.uploadFile(
                    tempFile, 
                    knowledgeBaseConfig.getDefaultDatasetId(), 
                    null
            );
            
            // 检查上传结果
            if (uploadResult == null) {
                throw new RuntimeException("知识库上传失败：API返回null");
            }
            
            // 第1步：先判断 code 是否为 "200"
            String code = uploadResult.getStr("code");
            if (!"200".equals(code)) {
                // code 不为 200，说明上传失败
                String message = uploadResult.getStr("message");
                String errorMsg = String.format("响应码: %s, 消息: %s", code, message);
                
                // 截断错误消息，避免超过数据库字段长度
                if (errorMsg.length() > 500) {
                    errorMsg = errorMsg.substring(0, 497) + "...";
                }
                
                // 更新失败状态，记录错误消息和重试次数
                int retryCount = resource.getRetryCount() == null ? 0 : resource.getRetryCount();
                int newRetryCount = retryCount + 1;
                
                updateSyncStatus(resource.getResourceId(), 3, null, errorMsg);
                updateRetryCount(resource.getResourceId(), newRetryCount);
                currentProgress.incrementFailed();
                
                logger.error("知识库上传失败 - {}", errorMsg);
                logger.warn("已更新重试次数为: {}/{}", newRetryCount, syncConfig.getMaxRetry());
                return;  // 直接返回，不继续执行
            }
            
            // 第2步：code 为 "200" 后，再获取 collectionId
            String collectionId = null;
            JSONObject data = uploadResult.getJSONObject("data");
            if (data != null) {
                collectionId = data.getStr("collectionId");
            }
            
            // 验证 collectionId
            if (collectionId == null || collectionId.isEmpty()) {
                String errorMsg = "响应码为200但未返回collectionId";
                
                // 更新失败状态，记录错误消息和重试次数
                int retryCount = resource.getRetryCount() == null ? 0 : resource.getRetryCount();
                int newRetryCount = retryCount + 1;
                
                updateSyncStatus(resource.getResourceId(), 3, null, errorMsg);
                updateRetryCount(resource.getResourceId(), newRetryCount);
                currentProgress.incrementFailed();
                
                logger.error("知识库上传失败 - {}", errorMsg);
                logger.warn("已更新重试次数为: {}/{}", newRetryCount, syncConfig.getMaxRetry());
                return;  // 直接返回，不继续执行
            }
            
            // 上传成功，记录处理结果
            logger.info("知识库上传成功");

            // 4. 更新状态为已同步（成功时清空错误消息，重置重试次数）
            logger.info("步骤4: 更新同步状态为已完成...");
            logger.info("知识库集合ID: {}", collectionId);
            updateSyncStatus(resource.getResourceId(), 2, collectionId, null);
            // 成功后重置重试次数为0
            updateRetryCount(resource.getResourceId(), 0);
            currentProgress.incrementSuccess();
            
            logger.info("========== 资源同步成功 ==========");
            logger.info("资源ID: {}", resource.getResourceId());
            logger.info("知识库集合ID: {}", collectionId);
            logger.info("=====================================");
            
        } catch (Exception e) {
            logger.error("========== 资源同步失败 ==========");
            logger.error("资源ID: {}", resource.getResourceId());
            logger.error("文件名: {}", resource.getOriginalFileName());
            logger.error("错误信息: {}", e.getMessage(), e);
            logger.error("=====================================");
            
            // 更新失败状态和重试次数
            int retryCount = resource.getRetryCount() == null ? 0 : resource.getRetryCount();
            int newRetryCount = retryCount + 1;
            
            // 截断错误消息，避免数据库字段长度限制
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 497) + "...";
            }
            
            updateSyncStatus(resource.getResourceId(), 3, null, errorMsg);
            updateRetryCount(resource.getResourceId(), newRetryCount);
            currentProgress.incrementFailed();
            
            logger.warn("资源同步失败，已更新重试次数为: {}/{}", newRetryCount, syncConfig.getMaxRetry());
            
        } finally {
            // 清理临时文件
            if (tempFile != null) {
                try {
                    downloadService.deleteTempFile(tempFile);
                    logger.debug("临时文件已清理: {}", tempFile.getAbsolutePath());
                } catch (Exception e) {
                    logger.warn("清理临时文件失败: {}", e.getMessage());
                }
            }
        }
    }
    
    /**
     * 查询待同步的资源列表
     * 
     * @return 待同步资源列表
     */
    private List<AirpResource> getPendingSyncResources() {
        logger.info("========== 开始查询待同步资源 ==========");
        logger.info("查询条件配置：");
        logger.info("  - 批量大小: {}", syncConfig.getBatchSize());
        logger.info("  - 最大重试次数: {}", syncConfig.getMaxRetry());
        
        QueryWrapper<AirpResource> wrapper = new QueryWrapper<>();
        
        // 查询条件：(未同步) 或 (失败且未超过最大重试次数)
        wrapper.and(w -> w
                .eq("knowledge_base_status", 0)  // 未同步
                .or(i -> i
                        .eq("knowledge_base_status", 3)  // 同步失败
                        .lt("retry_count", syncConfig.getMaxRetry())  // 且未超过最大重试次数
                )
        );
        
        // 只查询未删除和已审核通过的资源
        wrapper.eq("del_flag", "0");
        wrapper.eq("audit_status", "1");
        
        // 排序：按创建时间升序
        wrapper.orderByAsc("create_time");
        
        // 限制数量
        wrapper.last("LIMIT " + syncConfig.getBatchSize());
        
        logger.info("MyBatis-Plus 查询条件：{}", wrapper.getSqlSegment());
        
        List<AirpResource> results = resourceMapper.selectList(wrapper);
        
        logger.info("查询结果数量: {}", results.size());
        if (results.isEmpty()) {
            logger.warn("========== 未查询到待同步资源，请检查数据库中是否有符合条件的数据 ==========");
            logger.warn("符合条件的数据应满足：");
            logger.warn("  1. knowledge_base_status = 0 (未同步)");
            logger.warn("     或 knowledge_base_status = 3 (同步失败) 且 retry_count < {}", syncConfig.getMaxRetry());
            logger.warn("  2. del_flag = '0' (未删除)");
            logger.warn("  3. audit_status = '1' (审核通过)");
        } else {
            logger.info("查询到待同步资源，ID列表: {}", 
                    results.stream().map(r -> r.getResourceId().toString()).reduce((a, b) -> a + ", " + b).orElse(""));
        }
        logger.info("========================================");
        
        return results;
    }
    
    /**
     * 更新同步状态
     * 
     * @param resourceId 资源ID
     * @param status 同步状态
     * @param knowledgeBaseId 知识库ID
     * @param errorMsg 错误信息
     */
    private void updateSyncStatus(Long resourceId, Integer status, String knowledgeBaseId, String errorMsg) {
        AirpResource resource = new AirpResource();
        resource.setResourceId(resourceId);
        resource.setKnowledgeBaseStatus(status);
        resource.setKnowledgeBaseId(knowledgeBaseId);
        resource.setKnowledgeBaseErrorMsg(errorMsg);
        
        // 不管成功或失败，都记录同步时间
        resource.setKnowledgeBaseSyncTime(new Date());
        
        resourceMapper.updateById(resource);
    }
    
    /**
     * 更新重试次数
     * 
     * @param resourceId 资源ID
     * @param retryCount 重试次数
     */
    private void updateRetryCount(Long resourceId, Integer retryCount) {
        AirpResource resource = new AirpResource();
        resource.setResourceId(resourceId);
        resource.setRetryCount(retryCount);
        resourceMapper.updateById(resource);
    }
    
    /**
     * 获取当前同步进度
     * 
     * @return 同步进度
     */
    public SyncProgress getCurrentProgress() {
        return currentProgress;
    }
    
    /**
     * 重置同步状态（用于重试失败的资源）
     * 
     * @param resourceId 资源ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void resetSyncStatus(Long resourceId) {
        AirpResource resource = new AirpResource();
        resource.setResourceId(resourceId);
        resource.setKnowledgeBaseStatus(0);
        resource.setKnowledgeBaseErrorMsg(null);
        resource.setRetryCount(0);
        resourceMapper.updateById(resource);
        
        logger.info("重置资源同步状态 - 资源ID: " + resourceId);
    }
}

