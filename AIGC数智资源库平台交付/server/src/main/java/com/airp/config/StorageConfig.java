package com.airp.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * StorageConfig
 * 
 * <p>文件存储配置，支持 OBS 与 MinIO 两种后端并提供基础超时等参数</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/16
 */
@Component
@ConfigurationProperties(prefix = "storage")
@Getter
@Setter
public class StorageConfig {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    
    /**
     * 存储类型：obs(华为云OBS) 或 minio
     * 这个type做为一级type，只用于对象存储。资源库用此配置。
     */
    // 默认使用华为云OBS
    private String type = "obs";
    
    /**
     * 华为云OBS配置
     */
    private ObsConfig obs = new ObsConfig();
    
    /**
     * MinIO配置
     */
    private MinioConfig minio = new MinioConfig();
    
    /**
     * 通用文件存储配置（头像、封面、视频等非资源库文件）
     */
    private CommonConfig common = new CommonConfig();
    
    // 使用 Lombok 生成访问器
    
    /**
     * 华为云OBS配置
     */
    @Getter
    @Setter
    public static class ObsConfig {
        private String endpoint;
        private String accessKeyId;
        private String secretAccessKey;
        private String bucketName;
        private String region;
        /** 总容量（字节，可选；用于计算剩余与百分比） */
        private Long capacityBytes;
        /** URL有效期（秒），默认1年（31536000秒） */
        private Long urlExpirationSeconds = 31536000L;
    }
    
    /**
     * MinIO配置
     */
    @Getter
    @Setter
    public static class MinioConfig {
        private String endpoint;
        private String accessKey;
        private String secretKey;
        private String bucketName;
        private boolean secure;
        // 超时配置（毫秒）
        private int connectTimeout = 10000;    // 连接超时，默认10秒
        private int readTimeout = 30000;       // 读取超时，默认30秒
        private int writeTimeout = 30000;      // 写入超时，默认30秒
        /** 总容量（字节，可选；用于计算剩余与百分比） */
        private Long capacityBytes;
        /** URL有效期（秒），默认1年（31536000秒） */
        private Integer urlExpirationSeconds = 31536000;
    }
    
    /**
     * 通用文件存储配置
     * 用于非资源库文件的存储（头像、封面、视频等）
     */
    @Getter
    @Setter
    public static class CommonConfig {
        /**
         * 存储类型：local(本地) 或 oss(对象存储)
         */
        private String type = "local";
        
        // ===== 对象存储配置（type=oss时生效） =====
        /**
         * 对象存储的bucket名称（可以和资源库相同或不同）
         */
        private String bucketName;
        
        /**
         * 在bucket中的根目录名，避免和资源库混淆
         */
        private String rootName = "common";
        
        // ===== 本地存储配置（type=local时生效） =====
        /**
         * 本地存储根路径
         */
        private String basePath = "/data/storage/local";
        
        /**
         * 本地文件的访问URL前缀
         */
        private String urlPrefix = "http://localhost:8089/files";
    }

    /**
     * 使用 JSON 内容覆盖当前配置。
     *
     * @param json JSON 字符串
     */
    public void loadFromJson(String json) throws java.io.IOException {
        StorageConfig parsed = parse(json);
        overwriteWith(parsed);
    }

    /**
     * 将另一个配置对象的值覆盖到当前实例。
     *
     * @param source 来源配置
     */
    public void overwriteWith(StorageConfig source) {
        if (source == null) {
            return;
        }
        BeanUtils.copyProperties(source, this);
        ensureDefaults();
    }

    /**
     * 解析 JSON 到 StorageConfig。
     *
     * @param json JSON 字符串
     * @return StorageConfig
     */
    public static StorageConfig parse(String json) throws java.io.IOException {
        if (StringUtils.isBlank(json)) {
            throw new java.io.IOException("配置内容为空");
        }
        StorageConfig parsed = OBJECT_MAPPER.readValue(json, StorageConfig.class);
        parsed.ensureDefaults();
        return parsed;
    }

    private void ensureDefaults() {
        if (this.obs == null) {
            this.obs = new ObsConfig();
        }
        if (this.minio == null) {
            this.minio = new MinioConfig();
        }
        if (this.common == null) {
            this.common = new CommonConfig();
        }
    }
} 