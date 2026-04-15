package com.airp.config;

import cn.dev33.satoken.sso.config.SaSsoClientConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

/**
 * SaTokenConfig
 * 
 * <p>自定义 Sa-Token SSO 客户端的 HTTP 调用实现，解决校验 Ticket 的请求发送</p>
 *
 * <p>备注：若未配置，将在 `SaSsoClientProcessor.instance.checkTicket` 时报 HTTP 发送器缺失错误。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Configuration
public class SaTokenConfig {
    
    /**
     * 配置 SSO 客户端
     */
    @Autowired
    public void configSsoClient(SaSsoClientConfig ssoClient) {
        ssoClient.sendHttp = new OkHttpUtilProcessor();
    }
}
