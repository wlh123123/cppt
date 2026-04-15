package com.airp.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * AsyncConfig
 * 
 * <p>异步任务配置类</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
@Slf4j
@Configuration
@EnableAsync
public class AsyncConfig {
    
    @Autowired
    private KnowledgeSyncConfig syncConfig;
    
    /**
     * 知识库同步任务线程池
     */
    @Bean("knowledgeSyncExecutor")
    public Executor knowledgeSyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        
        // 核心线程数
        executor.setCorePoolSize(syncConfig.getThreadPoolSize());
        
        // 最大线程数
        executor.setMaxPoolSize(syncConfig.getThreadPoolSize() * 2);
        
        // 队列容量
        executor.setQueueCapacity(500);
        
        // 线程空闲时间（秒）
        executor.setKeepAliveSeconds(60);
        
        // 线程名前缀
        executor.setThreadNamePrefix("knowledge-sync-");
        
        // 拒绝策略：由调用线程执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        
        // 等待所有任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        
        // 等待时间（秒）
        executor.setAwaitTerminationSeconds(60);
        
        executor.initialize();
        
        log.info("知识库同步线程池已初始化 - 核心线程数: {}, 最大线程数: {}", 
                syncConfig.getThreadPoolSize(), syncConfig.getThreadPoolSize() * 2);
        
        return executor;
    }
}
