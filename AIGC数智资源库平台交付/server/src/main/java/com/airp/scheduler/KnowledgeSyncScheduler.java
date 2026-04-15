package com.airp.scheduler;

import com.airp.config.KnowledgeSyncConfig;
import com.airp.service.knowledge.FileDownloadService;
import com.airp.service.knowledge.KnowledgeSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * KnowledgeSyncScheduler
 * 
 * <p>知识库同步定时任务调度器</p>
 * <p>包含防重入机制，确保同一时间只有一个同步任务在执行</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
//@Component
public class KnowledgeSyncScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(KnowledgeSyncScheduler.class);
    
    /**
     * 同步任务执行标志（防重入）
     */
    private final AtomicBoolean isSyncing = new AtomicBoolean(false);
    
    /**
     * 清理任务执行标志（防重入）
     */
    private final AtomicBoolean isCleaning = new AtomicBoolean(false);
    
    @Autowired
    private KnowledgeSyncService syncService;
    
    @Autowired
    private FileDownloadService downloadService;
    
    @Autowired
    private KnowledgeSyncConfig syncConfig;
    
    /**
     * 定时执行知识库同步任务
     * 默认每5分钟执行一次
     * 包含防重入机制，如果上一个任务还在执行，则跳过本次
     */
    @Scheduled(cron = "${knowledge-sync.cron:0 */1 * * * ?}")
    public void scheduledSync() {
        if (!syncConfig.getEnabled()) {
            logger.debug("知识库同步定时任务已禁用");
            return;
        }
        
        // 防重入检查：如果正在同步，则跳过本次
        if (!isSyncing.compareAndSet(false, true)) {
            logger.warn("知识库同步任务正在执行中，跳过本次触发");
            return;
        }
        
        logger.info("========== 知识库定时同步任务开始 ==========");
        
        try {
            CompletableFuture<KnowledgeSyncService.SyncProgress> future = syncService.executeBatchSync();
            
            // 等待任务完成
            KnowledgeSyncService.SyncProgress progress = future.get();
            
            logger.info("========== 知识库定时同步任务完成 - " + progress + " ==========");
            
        } catch (Exception e) {
            logger.error("知识库定时同步任务失败: " + e.getMessage(), e);
        } finally {
            // 重置标志位，允许下次执行
            isSyncing.set(false);
        }
    }
    
    /**
     * 定时清理过期的临时文件
     * 每小时执行一次
     * 包含防重入机制
     */
    @Scheduled(cron = "0 0 * * * ?")
    public void cleanExpiredTempFiles() {
        if (!syncConfig.getAutoClean()) {
            return;
        }
        
        // 防重入检查：如果正在清理，则跳过本次
        if (!isCleaning.compareAndSet(false, true)) {
            logger.warn("临时文件清理任务正在执行中，跳过本次触发");
            return;
        }
        
        logger.info("开始清理过期临时文件");
        
        try {
            downloadService.cleanExpiredTempFiles(syncConfig.getCleanInterval());
        } catch (Exception e) {
            logger.error("清理临时文件失败: " + e.getMessage(), e);
        } finally {
            // 重置标志位，允许下次执行
            isCleaning.set(false);
        }
    }
}

