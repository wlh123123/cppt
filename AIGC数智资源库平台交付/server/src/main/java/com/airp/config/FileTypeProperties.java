package com.airp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 文件类型配置属性
 * 
 * @author airp
 * @since 2025-10-19
 */
@Data
@Component
@ConfigurationProperties(prefix = "airp")
public class FileTypeProperties {
    
    /**
     * 文件类型列表
     */
    private List<FileType> fileTypes;
    
    /**
     * 文件类型定义
     */
    @Data
    public static class FileType {
        /**
         * 显示名称（前端显示）
         */
        private String name;
        
        /**
         * 类型代码（唯一标识）
         */
        private String code;
        
        /**
         * 文件扩展名列表
         */
        private List<String> extensions;
        
        /**
         * 分类（document, image, video, audio, archive等）
         */
        private String category;
    }
    
    /**
     * 根据扩展名查找文件类型
     * 
     * @param extension 文件扩展名（不带点）
     * @return 文件类型，未找到返回null
     */
    public FileType findByExtension(String extension) {
        if (extension == null || fileTypes == null) {
            return null;
        }
        
        String ext = extension.toLowerCase();
        for (FileType fileType : fileTypes) {
            if (fileType.getExtensions() != null && 
                fileType.getExtensions().contains(ext)) {
                return fileType;
            }
        }
        return null;
    }
    
    /**
     * 根据类型代码查找文件类型
     * 
     * @param code 类型代码
     * @return 文件类型，未找到返回null
     */
    public FileType findByCode(String code) {
        if (code == null || fileTypes == null) {
            return null;
        }
        
        for (FileType fileType : fileTypes) {
            if (code.equals(fileType.getCode())) {
                return fileType;
            }
        }
        return null;
    }
    
    /**
     * 根据类型代码获取所有扩展名
     * 
     * @param code 类型代码
     * @return 扩展名列表
     */
    public List<String> getExtensionsByCode(String code) {
        FileType fileType = findByCode(code);
        return fileType != null ? fileType.getExtensions() : null;
    }
}

