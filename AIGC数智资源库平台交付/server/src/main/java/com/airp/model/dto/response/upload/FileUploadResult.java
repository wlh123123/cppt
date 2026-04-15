package com.airp.model.dto.response.upload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * FileUploadResult
 * 
 * <p>文件上传结果 DTO</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/17
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResult implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 文件访问URL
     */
    private String url;
    
    /**
     * 文件名
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 存储路径（相对路径）
     */
    private String storagePath;
}
















