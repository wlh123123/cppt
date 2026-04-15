package com.airp.runner;

import com.airp.service.config.ConfigManageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * ConfigInitRunner
 *
 * <p>应用启动时加载配置中心中的关键配置。</p>
 */
@Component
public class ConfigInitRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ConfigInitRunner.class);

    @Resource
    private ConfigManageService configManageService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            configManageService.initializeStorageConfig();
        } catch (Exception ex) {
            log.error("启动加载 storage 配置失败，将使用默认配置", ex);
        }
    }
}







































