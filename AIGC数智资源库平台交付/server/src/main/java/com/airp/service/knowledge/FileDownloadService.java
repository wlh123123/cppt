package com.airp.service.knowledge;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.IdUtil;
import com.airp.config.KnowledgeSyncConfig;
import com.airp.model.entity.resource.AirpResource;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * FileDownloadService
 * 
 * <p>文件下载处理服务，负责从对象存储下载文件到本地临时目录</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/15
 */
@Service
public class FileDownloadService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileDownloadService.class);
    
    @Autowired
    private FileStorageServiceFactory storageServiceFactory;
    
    @Autowired
    private KnowledgeSyncConfig syncConfig;
    
    /**
     * 从对象存储下载文件到临时目录
     * 
     * @param resource 资源信息
     * @return 下载后的本地文件，失败返回null
     */
    public File downloadResourceFile(AirpResource resource) {
        InputStream inputStream = null;
        OutputStream outputStream = null;
        File tempFile = null;
        
        try {
            logger.info("开始下载文件 - 资源ID: " + resource.getResourceId() + ", 文件名: " + resource.getOriginalFileName());
            
            // 1. 获取存储服务
            IFileStorageService storageService = storageServiceFactory.getStorageService(resource.getStorageType());
            if (storageService == null) {
                logger.error("无法获取存储服务 - 存储类型: " + resource.getStorageType());
                return null;
            }
            
            // 2. 检查文件是否存在
            if (!storageService.fileExists(resource.getStoragePath())) {
                logger.error("文件不存在 - 存储路径: " + resource.getStoragePath());
                return null;
            }
            
            // 3. 下载文件流
            inputStream = storageService.downloadFile(resource.getStoragePath());
            if (inputStream == null) {
                logger.error("下载文件流失败 - 存储路径: " + resource.getStoragePath());
                return null;
            }
            
            // 4. 创建临时目录
            File tempDir = new File(syncConfig.getTempDir());
            if (!tempDir.exists()) {
                tempDir.mkdirs();
                logger.info("创建临时目录: " + tempDir.getAbsolutePath());
            }
            
            // 5. 生成临时文件名: temp_{resourceId}_{uuid}.{ext}
            String fileExtension = FileUtil.extName(resource.getOriginalFileName());
            String tempFileName = String.format("temp_%d_%s.%s", 
                    resource.getResourceId(), 
                    IdUtil.simpleUUID(), 
                    fileExtension);
            tempFile = new File(tempDir, tempFileName);
            
            // 6. 写入临时文件
            outputStream = new FileOutputStream(tempFile);
            byte[] buffer = new byte[8192];
            int bytesRead;
            long totalBytes = 0;
            
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
                totalBytes += bytesRead;
            }
            
            outputStream.flush();
            
            logger.info("文件下载成功 - 资源ID: " + resource.getResourceId() + 
                    ", 大小: " + totalBytes + " bytes, 临时文件: " + tempFile.getAbsolutePath());
            
            // 7. 验证文件大小（可选）
            if (resource.getFileSize() != null && tempFile.length() != resource.getFileSize()) {
                logger.warn("文件大小不匹配 - 预期: " + resource.getFileSize() +
                        " bytes, 实际: " + tempFile.length() + " bytes");
            }
            
            return tempFile;
            
        } catch (Exception e) {
            logger.error("下载文件失败 - 资源ID: " + resource.getResourceId() + ", 错误: " + e.getMessage(), e);
            
            // 失败时删除临时文件
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
            
            return null;
            
        } finally {
            // 关闭流
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (Exception e) {
                logger.warn("关闭文件流失败: " + e.getMessage());
            }
        }
    }
    
    /**
     * 删除临时文件
     * 
     * @param tempFile 临时文件
     */
    public void deleteTempFile(File tempFile) {
        if (tempFile != null && tempFile.exists()) {
            try {
                if (tempFile.delete()) {
                    logger.debug("删除临时文件成功: " + tempFile.getAbsolutePath());
                } else {
                    logger.warn("删除临时文件失败: " + tempFile.getAbsolutePath());
                }
            } catch (Exception e) {
                logger.warn("删除临时文件异常: " + tempFile.getAbsolutePath() + ", " + e.getMessage(), e);
            }
        }
    }
    
    /**
     * 清理所有临时文件
     */
    public void cleanAllTempFiles() {
        try {
            File tempDir = new File(syncConfig.getTempDir());
            if (!tempDir.exists()) {
                return;
            }
            
            File[] files = tempDir.listFiles((dir, name) -> name.startsWith("temp_"));
            if (files == null || files.length == 0) {
                logger.debug("没有需要清理的临时文件");
                return;
            }
            
            int deletedCount = 0;
            for (File file : files) {
                if (file.delete()) {
                    deletedCount++;
                }
            }
            
            logger.info("清理临时文件完成 - 总数: " + files.length + ", 已删除: " + deletedCount);
            
        } catch (Exception e) {
            logger.error("清理临时文件失败: " + e.getMessage(), e);
        }
    }
    
    /**
     * 清理超时的临时文件（超过指定时间未使用的文件）
     * 
     * @param timeoutMillis 超时时间（毫秒）
     */
    public void cleanExpiredTempFiles(long timeoutMillis) {
        try {
            File tempDir = new File(syncConfig.getTempDir());
            if (!tempDir.exists()) {
                return;
            }
            
            File[] files = tempDir.listFiles((dir, name) -> name.startsWith("temp_"));
            if (files == null || files.length == 0) {
                return;
            }
            
            long currentTime = System.currentTimeMillis();
            int deletedCount = 0;
            
            for (File file : files) {
                long fileAge = currentTime - file.lastModified();
                if (fileAge > timeoutMillis) {
                    if (file.delete()) {
                        deletedCount++;
                        logger.debug("删除过期临时文件: " + file.getName() + ", 文件年龄: " + fileAge + " ms");
                    }
                }
            }
            
            if (deletedCount > 0) {
                logger.info("清理过期临时文件完成 - 已删除: " + deletedCount);
            }
            
        } catch (Exception e) {
            logger.error("清理过期临时文件失败: " + e.getMessage(), e);
        }
    }
}

