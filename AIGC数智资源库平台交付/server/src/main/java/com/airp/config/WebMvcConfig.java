package com.airp.config;

import com.airp.common.core.interceptor.UserProfileInterceptor;
import com.airp.common.core.interceptor.DynamicDataSourceInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;

/**
 * WebMvcConfig
 * 
 * <p>全局 CORS 策略配置，允许跨域访问并对文件预览接口进行额外放行设置</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer
{
    private final UserProfileInterceptor userProfileInterceptor;
    // 2026/01/01 添加多数据源
    //private final DynamicDataSourceInterceptor dynamicDataSourceInterceptor;

    @Autowired
    private StorageConfig storageConfig;

    public WebMvcConfig(UserProfileInterceptor userProfileInterceptor) {
        this.userProfileInterceptor = userProfileInterceptor;
    }

//    public WebMvcConfig(UserProfileInterceptor userProfileInterceptor,
//                        DynamicDataSourceInterceptor dynamicDataSourceInterceptor) {
//        this.userProfileInterceptor = userProfileInterceptor;
//        this.dynamicDataSourceInterceptor = dynamicDataSourceInterceptor;
//    }

    /**
     * 配置跨域访问
     * 允许vue-office组件访问预览接口
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
        
        // 特别为文件预览接口配置CORS，预览接口不需要认证
        registry.addMapping("/resource/preview/**")
                .allowedOrigins("*")
                .allowedMethods("GET", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(false)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
//        // 设置最高优先级（数字越小优先级越高）
//        registry.addInterceptor(dynamicDataSourceInterceptor)
//                .addPathPatterns("/**")
//                .excludePathPatterns(
//                        "/swagger-ui/**", "/swagger-resources/**", "/v2/api-docs",
//                        "/webjars/**", "/error"
//                )
//                .order(0);

        registry.addInterceptor(userProfileInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/sso/**",
                        "/swagger-ui/**", "/swagger-resources/**", "/v2/api-docs",
                        "/webjars/**", "/error"
                );
    }
    
    /**
     * 配置静态资源映射
     * 用于本地存储模式时访问上传的文件
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 只有在本地存储模式下才配置静态资源映射
        StorageConfig.CommonConfig commonConfig = storageConfig.getCommon();
        
        if ("local".equalsIgnoreCase(commonConfig.getType())) {
            String basePath = commonConfig.getBasePath();
            
            // 确保路径以 / 结尾
            if (!basePath.endsWith("/")) {
                basePath = basePath + "/";
            }
            
            // 配置资源映射：/files/** -> file:{basePath}
            registry.addResourceHandler("/files/**")
                    .addResourceLocations("file:" + basePath);
            
            System.out.println("静态资源映射已配置：/files/** -> file:" + basePath);
        }
    }
} 