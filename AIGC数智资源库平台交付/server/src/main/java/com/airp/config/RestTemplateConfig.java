package com.airp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplateConfig
 * 
 * <p>提供 RestTemplate Bean 以支持远程 HTTP 调用。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Configuration
public class RestTemplateConfig
{
    @Bean
    public RestTemplate restTemplate()
    {
        return new RestTemplate();
    }
}


































