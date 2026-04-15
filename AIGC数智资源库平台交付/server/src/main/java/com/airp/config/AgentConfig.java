package com.airp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * AgentConfig
 *
 * <p>智能体API配置类</p>
 * <p>配置FastGPT智能体平台的接口地址、密钥和超时设置</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025/10/21
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "external.agent")
public class AgentConfig {

    /**
     * FastGPT基础聊天接口地址
     */
    private String baseChatUrl;

    /**
     * 资料检索密钥
     */
    private String materialSearchToken;

    /**
     * 填空题批改密钥
     */
    private String fillBlankGradingToken;

    /**
     * 问答题批改密钥
     */
    private String qaGradingToken;

    /**
     * 题目生成密钥
     */
    private String generateQuestionToken;

    /**
     * 题目修改密钥
     */
    private String modifyQuestionToken;

    /**
     * 请求超时时间（毫秒）
     */
    private Integer timeout;

    /**
     * 连接超时时间（毫秒）
     */
    private Integer connectionTimeout;

    /**
     * 读取超时时间（毫秒）
     */
    private Integer readTimeout;
}

