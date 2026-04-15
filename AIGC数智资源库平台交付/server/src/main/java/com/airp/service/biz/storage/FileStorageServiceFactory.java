package com.airp.service.biz.storage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.airp.config.StorageConfig;

/**
 * 文件存储服务工厂类
 * 
 * @author airp
 * @date 2025-01-16
 */
@Component
public class FileStorageServiceFactory {
    
    @Autowired
    private StorageConfig storageConfig;
    
    @Autowired
    @Qualifier("huaweiObsStorageService")
    private IFileStorageService huaweiObsStorageService;
    
    @Autowired
    @Qualifier("minioStorageService")
    private IFileStorageService minioStorageService;
    
    @Autowired
    @Qualifier("localStorageService")
    private IFileStorageService localStorageService;
    
    /**
     * 获取资源库存储服务实例（根据配置文件的一级type）
     * 
     * @return 文件存储服务实例
     */
    public IFileStorageService getStorageService() {
        String storageType = storageConfig.getType();
        
        if ("obs".equalsIgnoreCase(storageType)) {
            return huaweiObsStorageService;
        } else if ("minio".equalsIgnoreCase(storageType)) {
            return minioStorageService;
        } else {
            // 默认使用华为云OBS
            return huaweiObsStorageService;
        }
    }
    
    /**
     * 根据指定的存储类型获取文件存储服务实例
     * 
     * @param storageType 存储类型 ("minio"、"obs" 或 "local")
     * @return 文件存储服务实例
     */
    public IFileStorageService getStorageService(String storageType) {
        if ("obs".equalsIgnoreCase(storageType)) {
            return huaweiObsStorageService;
        } else if ("minio".equalsIgnoreCase(storageType)) {
            return minioStorageService;
        } else if ("local".equalsIgnoreCase(storageType)) {
            return localStorageService;
        } else {
            // 默认使用华为云OBS
            return huaweiObsStorageService;
        }
    }
    
    /**
     * 获取通用文件存储服务实例（用于头像、封面、视频等非资源库文件）
     * 根据 storage.common.type 配置决定使用本地存储还是对象存储
     * 
     * @return 文件存储服务实例
     */
    public IFileStorageService getCommonStorageService() {
        StorageConfig.CommonConfig commonConfig = storageConfig.getCommon();
        String commonType = commonConfig.getType();
        
        if ("local".equalsIgnoreCase(commonType)) {
            // 使用本地存储
            return localStorageService;
        } else if ("oss".equalsIgnoreCase(commonType)) {
            // 使用对象存储，继承一级type配置
            return getStorageService();
        } else {
            // 默认使用本地存储
            return localStorageService;
        }
    }
    
    /**
     * 获取当前资源库使用的存储类型
     * 
     * @return 存储类型
     */
    public String getCurrentStorageType() {
        return storageConfig.getType();
    }
    
    /**
     * 获取当前通用文件使用的存储类型
     * 
     * @return 存储类型 ("local" 或 "oss")
     */
    public String getCommonStorageType() {
        return storageConfig.getCommon().getType();
    }
} 