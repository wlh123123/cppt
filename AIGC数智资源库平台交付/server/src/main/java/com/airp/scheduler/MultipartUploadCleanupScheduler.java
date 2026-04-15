package com.airp.scheduler;

import com.airp.service.biz.upload.DirectOssMultipartService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * MultipartUploadCleanupScheduler
 * 
 * <p>分片上传清理定时任务调度器</p>
 * <p>定期清理MinIO中过期的未完成Multipart Upload，释放存储空间</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/12/07
 */
@Component
public class MultipartUploadCleanupScheduler {
    
    private static final Logger log = LoggerFactory.getLogger(MultipartUploadCleanupScheduler.class);
    
    /**
     * 清理任务执行标志（防重入）
     */
    private final AtomicBoolean isCleaning = new AtomicBoolean(false);
    
    @Autowired
    private DirectOssMultipartService directOssMultipartService;
    
    /**
     * 是否启用定时任务
     */
    @Value("${airp.file.upload.multipart.cleanup.enabled:true}")
    private Boolean enabled;
    
    /**
     * 定时任务cron表达式（默认每天凌晨2点执行）
     */
    @Value("${airp.file.upload.multipart.cleanup.cron:0 0 2 * * ?}")
    private String cron;
    
    /**
     * 过期天数（超过此天数的未完成上传将被清理，默认7天）
     */
    @Value("${airp.file.upload.multipart.cleanup.expire-days:7}")
    private Integer expireDays;
    
    /**
     * 定时清理过期的未完成Multipart Upload
     * 默认每天凌晨2点执行一次
     * 包含防重入机制，如果上一个任务还在执行，则跳过本次
     */
    @Scheduled(cron = "${airp.file.upload.multipart.cleanup.cron:0 0 2 * * ?}")
    public void scheduledCleanupIncompleteUploads() {
        if (enabled == null || !enabled) {
            log.debug("分片上传清理定时任务已禁用");
            return;
        }
        
        // 防重入检查：如果正在清理，则跳过本次
        if (!isCleaning.compareAndSet(false, true)) {
            log.warn("分片上传清理任务正在执行中，跳过本次触发");
            return;
        }
        
        log.info("========== 分片上传清理定时任务开始 ==========");
        
        try {
            int actualExpireDays = expireDays != null && expireDays > 0 ? expireDays : 7;
            log.info("清理超过{}天的未完成Multipart Upload", actualExpireDays);
            
            int cleanedCount = directOssMultipartService.cleanupIncompleteMultipartUploads(actualExpireDays);
            
            log.info("========== 分片上传清理定时任务完成 - 清理数量: {} ==========", cleanedCount);
            
        } catch (Exception e) {
            log.error("分片上传清理定时任务失败: {}", e.getMessage(), e);
        } finally {
            // 重置标志位，允许下次执行
            isCleaning.set(false);
        }
    }
}








