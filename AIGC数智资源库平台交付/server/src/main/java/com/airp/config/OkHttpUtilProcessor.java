package com.airp.config;

import cn.dev33.satoken.sso.function.SendHttpFunction;
import okhttp3.*;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * OkHttpUtilProcessor
 * 
 * <p>Sa-Token SSO 客户端 HTTP 发送器实现，基于 OkHttp 完成 GET 请求</p>
 *
 * <p>与 `SaTokenConfig` 配合用于 Ticket 校验场景。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Component
public class OkHttpUtilProcessor implements SendHttpFunction {

    private final OkHttpClient okHttpClient = new OkHttpClient();

    @Override
    public String apply(String url) {
        try {
            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();

            Response response = okHttpClient.newCall(request).execute();
            return response.body().string();
        } catch (IOException e) {
            throw new RuntimeException("HTTP请求失败: " + e.getMessage(), e);
        }
    }
}
