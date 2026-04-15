package com.airp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * KnowledgeBaseConfig
 * 
 * <p>知识库API配置类</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "external.knowledge-base")
public class KnowledgeBaseConfig {
    
    /**
     * 知识库上传文件完整URL
     */
    private String uploadUrl;
    
    /**
     * 授权Token
     */
    private String authToken;
    
    /**
     * 默认知识库ID
     */
    private String defaultDatasetId;
    
    /**
     * 数据处理方式 (chunk: 按文本长度分割, qa: 问答对提取)
     */
    private String trainingType;
    
    /**
     * 分块大小
     */
    private Integer chunkSize;
    
    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout;
    
    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout;
}

