package com.airp.scheduler;

import com.airp.mapper.upload.AirpFileUploadTaskMapper;
import com.airp.model.entity.upload.AirpFileUploadTask;
import com.airp.model.enums.UploadTaskStatus;
import com.airp.service.biz.upload.ResumableUploadService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * ResumableUploadScheduler
 * 
 * <p>断点续传OSS上传定时任务调度器</p>
 * <p>定期检查任务表中状态为"合并完成"的任务，批量上传到OSS</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/18
 */
@Component
public class ResumableUploadScheduler {
    
    private static final Logger log = LoggerFactory.getLogger(ResumableUploadScheduler.class);
    
    /**
     * 上传任务执行标志（防重入）
     */
    private final AtomicBoolean isUploading = new AtomicBoolean(false);
    
    @Autowired
    private AirpFileUploadTaskMapper taskMapper;
    
    @Autowired
    private ResumableUploadService resumableUploadService;
    
    /**
     * 是否启用定时任务
     */
    @Value("${airp.file.upload.resumable.scheduler.enabled:true}")
    private Boolean enabled;
    
    /**
     * 定时任务cron表达式
     */
    @Value("${airp.file.upload.resumable.scheduler.cron:0 */1 * * * ?}")
    private String cron;
    
    /**
     * 每批处理的任务数量
     */
    @Value("${airp.file.upload.resumable.scheduler.batch-size:10}")
    private Integer batchSize;
    
    /**
     * 定时执行OSS上传任务
     * 默认每1分钟执行一次
     * 包含防重入机制，如果上一个任务还在执行，则跳过本次
     */
    @Scheduled(cron = "${airp.file.upload.resumable.scheduler.cron:0 */1 * * * ?}")
    public void scheduledUploadToOss() {
        if (enabled == null || !enabled) {
            log.debug("断点续传OSS上传定时任务已禁用");
            return;
        }
        
        // 防重入检查：如果正在上传，则跳过本次
        if (!isUploading.compareAndSet(false, true)) {
            log.warn("断点续传OSS上传任务正在执行中，跳过本次触发");
            return;
        }
        
        log.info("========== 断点续传OSS上传定时任务开始 ==========");
        
        try {
            // 查询状态为"合并完成"（状态3）且业务类型为"resource"或"attachment"的任务
            // 注意：非资源/附件类型（如课程视频）在mergeChunks时已经同步上传OSS，不需要定时任务处理
            List<AirpFileUploadTask> allTasks = taskMapper.selectByTaskStatus(UploadTaskStatus.MERGED.getCode());
            List<AirpFileUploadTask> tasks = allTasks.stream()
                    .filter(task -> {
                        return "resource".equals(task.getBusinessType()) ||
                                "attachment".equals(task.getBusinessType());
                    })
                    .collect(java.util.stream.Collectors.toList());
            
            if (tasks.isEmpty()) {
                log.debug("没有待上传OSS的资源/附件上传任务");
                return;
            }
            
            log.info("查询到待上传OSS的资源/附件上传任务数量: {} (总任务数: {})", tasks.size(), allTasks.size());
            
            // 限制每批处理数量
            int processCount = Math.min(tasks.size(), batchSize);
            int successCount = 0;
            int failCount = 0;
            
            for (int i = 0; i < processCount; i++) {
                AirpFileUploadTask task = tasks.get(i);
                try {
                    log.info("开始上传OSS: taskCode={}, fileName={}", task.getTaskCode(), task.getFileName());
                    
                    boolean success = resumableUploadService.uploadToOss(task.getTaskId());
                    
                    if (success) {
                        successCount++;
                        log.info("OSS上传成功: taskCode={}, fileName={}", task.getTaskCode(), task.getFileName());
                    } else {
                        failCount++;
                        log.warn("OSS上传失败: taskCode={}, fileName={}", task.getTaskCode(), task.getFileName());
                    }
                } catch (Exception e) {
                    failCount++;
                    log.error("OSS上传异常: taskCode={}, fileName={}, error={}", 
                            task.getTaskCode(), task.getFileName(), e.getMessage(), e);
                }
            }
            
            log.info("========== 断点续传OSS上传定时任务完成 - 成功: {}, 失败: {}, 总数: {} ==========", 
                    successCount, failCount, processCount);
            
        } catch (Exception e) {
            log.error("断点续传OSS上传定时任务失败: {}", e.getMessage(), e);
        } finally {
            // 重置标志位，允许下次执行
            isUploading.set(false);
        }
    }
}

