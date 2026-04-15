package com.airp.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 文件上传与预览配置属性
 * 
 * @author airp
 * @version 2.0
 * @since 2025-01-18
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "airp.file")
public class FileConfigProperties {
    
    /**
     * 上传配置
     */
    private UploadConfig upload;
    
    /**
     * 预览配置
     */
    private PreviewConfig preview;

    /**
     * 检查文件类型是否允许上传
     * 
     * @param fileType 文件类型（扩展名）
     * @return true表示允许上传，false表示不允许
     */
    public boolean isUploadAllowed(String fileType) {
        if (fileType == null || upload == null || upload.getAllowedExtensions() == null) {
            return false;
        }
        return upload.getAllowedExtensions().contains(fileType.toLowerCase());
    }
    
    /**
     * 检查文件类型是否可预览
     * 
     * @param fileType 文件类型（扩展名）
     * @return true表示可预览，false表示不可预览
     */
    public boolean isPreviewable(String fileType) {
        if (fileType == null || preview == null) {
            return false;
        }
        
        String lowerType = fileType.toLowerCase();
        
        // 检查是否在可直接预览列表中
        if (preview.getEnabledExtensions() != null && 
            preview.getEnabledExtensions().contains(lowerType)) {
            return true;
        }
        
        // 检查是否在需要转换预览的文档列表中
        return preview.getDocumentExtensions() != null &&
                preview.getDocumentExtensions().contains(lowerType);
    }
    
    /**
     * 检查文件类型是否为文档类型（需要转换预览）
     * 
     * @param fileType 文件类型（扩展名）
     * @return true表示是文档类型，false表示不是
     */
    public boolean isDocumentType(String fileType) {
        if (fileType == null || preview == null || preview.getDocumentExtensions() == null) {
            return false;
        }
        return preview.getDocumentExtensions().contains(fileType.toLowerCase());
    }
    
    /**
     * 检查文件类型是否为文本类型（可获取内容）
     * 
     * @param fileType 文件类型（扩展名）
     * @return true表示是文本类型，false表示不是
     */
    public boolean isTextFile(String fileType) {
        if (fileType == null || preview == null || preview.getTextExtensions() == null) {
            return false;
        }
        return preview.getTextExtensions().contains(fileType.toLowerCase());
    }
    
    /**
     * 检查文件大小是否超过限制
     * 
     * @param fileSizeBytes 文件大小（字节）
     * @return true表示超过限制，false表示未超过
     */
    public boolean isFileSizeExceeded(long fileSizeBytes) {
        if (upload == null || upload.getMaxFileSize() == null) {
            return false;
        }
        
        // 将配置的MB转换为字节
        long maxSizeBytes = upload.getMaxFileSize() * 1024L * 1024L;
        return fileSizeBytes > maxSizeBytes;
    }
    
    /**
     * 获取允许上传的文件类型描述（用于前端显示）
     * 
     * @return 文件类型描述字符串，如 ".pdf,.doc,.docx"
     */
    public String getAllowedExtensionsDesc() {
        if (upload == null || upload.getAllowedExtensions() == null) {
            return "";
        }
        return "." + String.join(",.", upload.getAllowedExtensions());
    }
    
    /**
     * 上传配置类
     */
    @Setter
    @Getter
    public static class UploadConfig {
        /**
         * 允许上传的文件扩展名（白名单）
         */
        private List<String> allowedExtensions;
        
        /**
         * 单文件最大大小（MB）
         */
        private Integer maxFileSize;
        
        /**
         * 批量上传最大文件数
         */
        private Integer maxBatchCount;

    }
    
    /**
     * 预览配置类
     */
    @Setter
    @Getter
    public static class PreviewConfig {
        /**
         * 可直接预览的文件扩展名（无需转换）
         */
        private List<String> enabledExtensions;
        
        /**
         * 需要转换预览的文档类型
         */
        private List<String> documentExtensions;
        
        /**
         * 文本文件类型（可获取内容）
         */
        private List<String> textExtensions;

    }
}

