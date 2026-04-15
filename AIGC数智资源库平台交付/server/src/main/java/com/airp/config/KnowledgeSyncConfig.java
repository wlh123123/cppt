package com.airp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * KnowledgeSyncConfig
 * 
 * <p>知识库同步任务配置类</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "task.knowledge-sync")
public class KnowledgeSyncConfig {
    
    /**
     * 是否启用定时任务
     */
    private Boolean enabled;
    
    /**
     * 定时任务cron表达式
     */
    private String cron;
    
    /**
     * 每批处理的数量
     */
    private Integer batchSize;
    
    /**
     * 线程池大小
     */
    private Integer threadPoolSize;
    
    /**
     * 最大重试次数
     */
    private Integer maxRetry;
    
    /**
     * 重试间隔（毫秒）
     */
    private Long retryInterval;
    
    /**
     * 临时文件目录
     */
    private String tempDir;
    
    /**
     * 是否自动清理临时文件
     */
    private Boolean autoClean;
    
    /**
     * 清理临时文件的间隔（毫秒）
     */
    private Long cleanInterval;
    
    /**
     * 单个文件处理超时时间（毫秒）
     */
    private Long fileTimeout;
}

