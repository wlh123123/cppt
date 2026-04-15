package com.airp;

import com.zaxxer.hikari.HikariDataSource;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.env.Environment;

/**
 * AIRP管理系统启动程序
 * 
 * 主要功能：
 * 1. Spring Boot应用启动入口
 * 2. 配置组件扫描范围，避免与外部模块冲突
 * 3. 系统启动成功提示
 * 
 * @author airp
 * @version 1.0.0
 * @since 2025-08-10
 */
@SpringBootApplication
//@SpringBootApplication(
//        // 2026/01/01 添加多数据源: 正在使用 druid-spring-boot-starter，而 dynamic-datasource-spring-boot-starter 默认可能使用 HikariCP，这可能会引起依赖冲突
//        exclude = {
//                // 排除 HikariCP 的自动配置，确保使用 Druid
//                HikariDataSource.class
//        }
//)
@org.springframework.scheduling.annotation.EnableAsync
@org.springframework.scheduling.annotation.EnableScheduling
@EnableAspectJAutoProxy(proxyTargetClass = true)
@MapperScan("com.airp.mapper")
@ComponentScan(basePackages = {
    "com.airp.config",           // 配置类
    "com.airp.controller",       // 控制器
    "com.airp.service",          // 服务接口
    "com.airp.service.biz",      // 服务实现
    "com.airp.mapper",           // 数据访问层
    "com.airp.common",           // 包含 aop 与 core
    "com.airp.exception",        // 异常处理
    "com.airp.scheduler",        // 定时任务调度器
    "com.airp.runner"            // 启动初始化 Runner
})
public class AirpAdminServerApplication
{
    /**
     * 应用程序主入口
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args)
    {
        // 启动Spring Boot应用
        ConfigurableApplicationContext context = SpringApplication.run(AirpAdminServerApplication.class, args);
        Environment env = context.getEnvironment();
        String port = env.getProperty("server.port");
        if (port == null || port.isEmpty())
        {
            port = env.getProperty("local.server.port", "[未知]");
        }
        
        // 输出启动成功信息
        System.out.println("(♥◠‿◠)ﾉﾞ  AIRP管理系统启动成功   ლ(´ڡ`ლ)ﾞ");
        System.out.println("系统启动时间: " + java.time.LocalDateTime.now());
        System.out.println("访问地址: http://localhost:" + port);
        System.out.println("API文档: http://localhost:" + port + "/swagger-ui.html");
    }
} 