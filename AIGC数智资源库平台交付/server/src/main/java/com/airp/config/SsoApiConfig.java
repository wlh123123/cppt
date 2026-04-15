package com.airp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * SsoApiConfig
 * 
 * <p>统一登录（SSO）相关可配置项，如基础地址、校验地址、票据路径等</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Configuration
@ConfigurationProperties(prefix = "external.sso")
@Getter
@Setter
public class SsoApiConfig {
    private String baseUrl;
    /**
     * 校验接口基础地址
     */
    private String validateBaseUrl;
    /**
     * 票据校验相对路径
     */
    private String validatePath;
    /**
     * 账号密码登录相对路径
     */
    private String loginPath = "/loginApi";
    /**
     * 根据token获取用户信息
     */
    private String userPath = "/sso/getUser";
    /**
     * 是否启用统一登录
     */
    private boolean enabled = true;
    /**
     * 租户码
     */
    private String tenantCode;
    /**
     * client标识
     */
    private String client;
    /**
     * 调用统一认证账号密码登录接口所需的内部token
     */
    private String loginToken;

    /**
     * 新的验票地址（用于 Sa-Token 框架验票）
     * 格式：完整URL，如：https://aigc.zhijiaoqiao.cn/iedu-user-api2/sso/doLoginByTicket
     */
    private String checkTicketUrl;

}

