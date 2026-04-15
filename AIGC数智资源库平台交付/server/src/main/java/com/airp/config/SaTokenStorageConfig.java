package com.airp.config;

import cn.dev33.satoken.dao.SaTokenDao;
import cn.dev33.satoken.dao.SaTokenDaoDefaultImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * SaTokenStorageConfig
 * 
 * <p>强制使用 Sa-Token 内存存储，避免引入 Redis 依赖。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Configuration
public class SaTokenStorageConfig {
    @org.springframework.context.annotation.Bean
    @org.springframework.context.annotation.Primary
    public cn.dev33.satoken.dao.SaTokenDao saTokenDao() {
        return new cn.dev33.satoken.dao.SaTokenDaoDefaultImpl();
    }
}



