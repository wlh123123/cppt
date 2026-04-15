package com.airp.service.biz.storage;

import java.io.InputStream;
import java.util.Map;

/**
 * 文件存储服务接口
 * 支持统一的存储ID和路径管理
 * 
 * @author airp
 * @date 2025-01-16
 */
public interface IFileStorageService {
    
    /**
     * 生成唯一的存储ID
     * 
     * @return 唯一的存储ID
     */
    String generateStorageId();
    
    /**
     * 根据文件名生成存储ID（文件名_时间戳格式）
     * 
     * @param fileName 文件名
     * @return 格式化的存储ID
     */
    String generateStorageId(String fileName);
    
    /**
     * 根据已有存储ID生成新的存储ID（用于复制/移动时的重命名）
     * 
     * @param existingStorageId 现有的存储ID
     * @return 新的存储ID（在原ID基础上添加-(2)、-(3)等）
     */
    String generateNewStorageId(String existingStorageId);
    
    /**
     * 根据存储ID生成存储路径
     * 
     * @param storageId 存储ID
     * @param fileName 文件名
     * @param resourceLibraryType 资源库类型
     * @return 存储路径
     */
    String generateStoragePath(String storageId, String fileName, String resourceLibraryType);
    
    /**
     * 根据存储ID生成文件夹存储路径
     * 
     * @param storageId 存储ID
     * @param folderName 文件夹名
     * @param resourceLibraryType 资源库类型
     * @return 存储路径
     */
    String generateFolderStoragePath(String storageId, String folderName, String resourceLibraryType);
    
    /**
     * 获取存储类型标识
     * 
     * @return 存储类型（"minio"或"obs"）
     */
    String getStorageType();
    
    /**
     * 创建目录
     * 
     * @param path 目录路径
     * @return 是否创建成功
     */
    boolean createDirectory(String path);
    
    /**
     * 删除目录
     * 
     * @param path 目录路径
     * @return 是否删除成功
     */
    boolean deleteDirectory(String path);
    
    /**
     * 上传文件
     * 
     * @param path 文件路径
     * @param inputStream 文件输入流
     * @param contentType 文件类型
     * @return 是否上传成功
     */
    boolean uploadFile(String path, InputStream inputStream, String contentType);
    
    /**
     * 删除文件
     * 
     * @param path 文件路径
     * @return 是否删除成功
     */
    boolean deleteFile(String path);
    
    /**
     * 检查文件是否存在
     * 
     * @param path 文件路径
     * @return 是否存在
     */
    boolean fileExists(String path);
    
    /**
     * 检查目录是否存在
     * 
     * @param path 目录路径
     * @return 是否存在
     */
    boolean directoryExists(String path);
    
    /**
     * 获取文件访问URL
     * 
     * @param path 文件路径
     * @return 文件访问URL
     */
    String getFileUrl(String path);

    /**
     * 移动文件
     * 
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @return 是否移动成功
     */
    boolean moveFile(String sourcePath, String targetPath);
    
    /**
     * 移动目录
     * 
     * @param sourcePath 源目录路径
     * @param targetPath 目标目录路径
     * @return 是否移动成功
     */
    boolean moveDirectory(String sourcePath, String targetPath);
    
    /**
     * 复制文件
     * 
     * @param sourcePath 源文件路径
     * @param targetPath 目标文件路径
     * @return 是否复制成功
     */
    boolean copyFile(String sourcePath, String targetPath);
    
    /**
     * 复制目录
     * 
     * @param sourcePath 源目录路径
     * @param targetPath 目标目录路径
     * @return 是否复制成功
     */
    boolean copyDirectory(String sourcePath, String targetPath);
    
    /**
     * 下载文件流
     * 
     * @param path 文件路径
     * @return 文件输入流
     */
    InputStream downloadFile(String path);
    
    /**
     * 获取文件元数据（文件大小、类型等）
     * 
     * @param path 文件路径
     * @return 文件元数据Map
     */
    Map<String, Object> getFileMetadata(String path);
    
    /**
     * 根据存储ID上传文件
     * 
     * @param storageId 存储ID
     * @param fileName 文件名
     * @param resourceLibraryType 资源库类型
     * @param inputStream 文件输入流
     * @param contentType 文件类型
     * @return 是否上传成功
     */
    boolean uploadFileByStorageId(String storageId, String fileName, String resourceLibraryType, InputStream inputStream, String contentType);
    
    /**
     * 根据存储ID获取文件访问URL
     * 
     * @param storageId 存储ID
     * @param fileName 文件名
     * @param resourceLibraryType 资源库类型
     * @return 文件访问URL
     */
    String getFileUrlByStorageId(String storageId, String fileName, String resourceLibraryType);
    
    /**
     * 根据存储ID删除文件
     * 
     * @param storageId 存储ID
     * @param fileName 文件名
     * @param resourceLibraryType 资源库类型
     * @return 是否删除成功
     */
    boolean deleteFileByStorageId(String storageId, String fileName, String resourceLibraryType);
    
    /**
     * 根据存储ID移动文件
     * 
     * @param sourceStorageId 源存储ID
     * @param targetStorageId 目标存储ID
     * @param fileName 文件名
     * @param sourceResourceLibraryType 源资源库类型
     * @param targetResourceLibraryType 目标资源库类型
     * @return 是否移动成功
     */
    boolean moveFileByStorageId(String sourceStorageId, String targetStorageId, String fileName, 
                               String sourceResourceLibraryType, String targetResourceLibraryType);
    
    /**
     * 根据存储ID复制文件
     * 
     * @param sourceStorageId 源存储ID
     * @param targetStorageId 目标存储ID
     * @param fileName 文件名
     * @param sourceResourceLibraryType 源资源库类型
     * @param targetResourceLibraryType 目标资源库类型
     * @return 是否复制成功
     */
    boolean copyFileByStorageId(String sourceStorageId, String targetStorageId, String fileName, 
                               String sourceResourceLibraryType, String targetResourceLibraryType);
} 