package com.airp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * OrgApiConfig
 * 
 * <p>组织接口配置，包含基础地址、租户标识与认证令牌等参数</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Configuration
@ConfigurationProperties(prefix = "external.org")
@Getter
@Setter
public class OrgApiConfig {
    private String baseUrl;
    private String xTenantKey;
    private String saToken;
}

