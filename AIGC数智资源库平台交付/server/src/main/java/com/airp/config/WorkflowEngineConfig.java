package com.airp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * WorkflowEngineConfig
 *
 * <p>流程引擎API配置类</p>
 * <p>配置流程引擎的接口地址、租户标识等</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/12/22
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "external.workflow-engine")
public class WorkflowEngineConfig {

    /**
     * 流程引擎基础地址
     */
    private String baseUrl;

    /**
     * 租户Key（X-Tenant-Key请求头）
     */
    private String tenantKey;

    /**
     * Token（satoken请求头，用于流程引擎认证）
     */
    private String saToken;

    /**
     * 默认流程部署ID
     */
    private String defaultDeployId;

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout = 30000;

    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout = 60000;
}






















