package com.airp.service.biz.storage;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.airp.config.StorageConfig;
import com.obs.services.ObsClient;
import com.obs.services.exception.ObsException;
import com.obs.services.model.DeleteObjectRequest;
import com.obs.services.model.ListObjectsRequest;
import com.obs.services.model.ObjectListing;
import com.obs.services.model.PutObjectRequest;
import com.obs.services.model.HttpMethodEnum;

/**
 * HuaweiObsStorageService
 * 
 * <p>华为云 OBS 文件存储服务实现，提供目录/文件的创建、删除、存在性检查、URL生成等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/16
 */
@Service("huaweiObsStorageService")
public class HuaweiObsStorageService implements IFileStorageService {
    
    private static final Logger logger = Logger.getLogger(HuaweiObsStorageService.class.getName());
    
    @Autowired
    private StorageConfig storageConfig;
    
    private ObsClient obsClient;
    
    /**
     * 获取OBS客户端
     */
    private ObsClient getObsClient() {
        if (obsClient == null) {
            try {
                StorageConfig.ObsConfig obsConfig = storageConfig.getObs();
                obsClient = new ObsClient(obsConfig.getAccessKeyId(), 
                                        obsConfig.getSecretAccessKey(), 
                                        obsConfig.getEndpoint());
                logger.info("华为云OBS客户端初始化成功，endpoint: " + obsConfig.getEndpoint());
            } catch (Exception e) {
                logger.severe("华为云OBS客户端初始化失败: " + e.getMessage());
                throw new RuntimeException("华为云OBS客户端初始化失败", e);
            }
        }
        return obsClient;
    }
    
    @Override
    public boolean createDirectory(String path) {
        try {
            // 确保路径以/结尾
            if (!path.endsWith("/")) {
                path = path + "/";
            }
            
            // 在OBS中创建目录实际上是通过创建一个空对象来实现的
            PutObjectRequest request = new PutObjectRequest();
            request.setBucketName(storageConfig.getObs().getBucketName());
            request.setObjectKey(path);
            request.setInput(new java.io.ByteArrayInputStream(new byte[0]));
            
            getObsClient().putObject(request);
            logger.info("华为云OBS目录创建成功: " + path);
            return true;
        } catch (ObsException e) {
            logger.severe("华为云OBS目录创建失败: " + path + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS目录创建异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean deleteDirectory(String path) {
        try {
            // 确保路径以/结尾
            if (!path.endsWith("/")) {
                path = path + "/";
            }
            
            // 列出目录下的所有对象
            ListObjectsRequest listRequest = new ListObjectsRequest(storageConfig.getObs().getBucketName());
            listRequest.setPrefix(path);
            ObjectListing objectListing = getObsClient().listObjects(listRequest);
            
            if (objectListing.getObjects().isEmpty()) {
                // 目录为空，直接删除目录对象
                DeleteObjectRequest deleteRequest = new DeleteObjectRequest();
                deleteRequest.setBucketName(storageConfig.getObs().getBucketName());
                deleteRequest.setObjectKey(path);
                getObsClient().deleteObject(deleteRequest);
            } else {
                // 删除目录下的所有对象
                for (com.obs.services.model.ObsObject obsObject : objectListing.getObjects()) {
                    DeleteObjectRequest deleteRequest = new DeleteObjectRequest();
                    deleteRequest.setBucketName(storageConfig.getObs().getBucketName());
                    deleteRequest.setObjectKey(obsObject.getObjectKey());
                    getObsClient().deleteObject(deleteRequest);
                }
                
                // 删除目录对象本身
                DeleteObjectRequest deleteDirRequest = new DeleteObjectRequest();
                deleteDirRequest.setBucketName(storageConfig.getObs().getBucketName());
                deleteDirRequest.setObjectKey(path);
                getObsClient().deleteObject(deleteDirRequest);
            }
            
            logger.info("华为云OBS目录删除成功: " + path);
            return true;
        } catch (ObsException e) {
            logger.severe("华为云OBS目录删除失败: " + path + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS目录删除异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean uploadFile(String path, InputStream inputStream, String contentType) {
        try {
            // 确保路径不以/开头
            if (path.startsWith("/")) {
                path = path.substring(1); // 移除开头的/
            }
            
            PutObjectRequest request = new PutObjectRequest();
            request.setBucketName(storageConfig.getObs().getBucketName());
            request.setObjectKey(path);
            request.setInput(inputStream);

            getObsClient().putObject(request);
            logger.info("华为云OBS文件上传成功: " + path);
            return true;
        } catch (ObsException e) {
            logger.severe("华为云OBS文件上传失败: " + path + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS文件上传异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean deleteFile(String path) {
        try {
            // 确保路径不以/开头
            if (path.startsWith("/")) {
                path = path.substring(1); // 移除开头的/
            }
            
            DeleteObjectRequest request = new DeleteObjectRequest();
            request.setBucketName(storageConfig.getObs().getBucketName());
            request.setObjectKey(path);
            
            getObsClient().deleteObject(request);
            logger.info("华为云OBS文件删除成功: " + path);
            return true;
        } catch (ObsException e) {
            logger.severe("华为云OBS文件删除失败: " + path + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS文件删除异常: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean fileExists(String path) {
        try {
            // 确保路径不以/开头
            if (path.startsWith("/")) {
                path = path.substring(1); // 移除开头的/
            }
            
            return getObsClient().doesObjectExist(storageConfig.getObs().getBucketName(), path);
        } catch (Exception e) {
            logger.warning("华为云OBS检查文件存在性失败: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean directoryExists(String path) {
        try {
            // 确保路径以/结尾
            if (!path.endsWith("/")) {
                path = path + "/";
            }
            
            // 在OBS中检查目录是否存在
            ListObjectsRequest request = new ListObjectsRequest(storageConfig.getObs().getBucketName());
            request.setPrefix(path);
            request.setMaxKeys(1);
            
            ObjectListing objectListing = getObsClient().listObjects(request);
            return !objectListing.getObjects().isEmpty();
        } catch (Exception e) {
            logger.warning("华为云OBS检查目录存在性失败: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public String getFileUrl(String path) {
        return generatePresignedUrl(path, HttpMethodEnum.GET, null);
    }

    /**
     * 生成用于上传的预签名URL（PUT）
     *
     * <p>当前主要用于前端直传 OSS 的场景。</p>
     *
     * @param path          对象路径
     * @param contentType   文件MIME类型（预留，当前未绑定）
     * @param expirySeconds 有效期（秒），为空时按配置默认处理
     * @return 预签名上传URL
     */
    public String generateUploadPresignedUrl(String path, String contentType, Long expirySeconds) {
        // contentType 目前不参与签名，仅作为将来扩展时的预留参数
        return generatePresignedUrl(path, HttpMethodEnum.PUT, expirySeconds);
    }

    /**
     * 内部通用预签名URL生成方法
     */
    private String generatePresignedUrl(String path, HttpMethodEnum method, Long customExpirySeconds) {
        try {
            // 确保路径不以/开头
            if (path.startsWith("/")) {
                path = path.substring(1); // 移除开头的/
            }

            long expirySeconds = customExpirySeconds != null
                    ? customExpirySeconds
                    : (storageConfig.getObs().getUrlExpirationSeconds() != null
                        ? storageConfig.getObs().getUrlExpirationSeconds()
                        : 604800L); // 默认7天

            return getObsClient().createSignedUrl(
                    method,
                    storageConfig.getObs().getBucketName(),
                    path,
                    null, // 不使用特殊参数
                    expirySeconds,
                    null,
                    null
            );
        } catch (Exception e) {
            logger.warning("华为云OBS生成预签名URL失败: " + path + ", method=" + method + ", 错误: " + e.getMessage());
            return null;
        }
    }

    @Override
    public boolean moveFile(String sourcePath, String targetPath) {
        try {
            // 确保路径不以/开头
            if (sourcePath.startsWith("/")) {
                sourcePath = sourcePath.substring(1);
            }
            if (targetPath.startsWith("/")) {
                targetPath = targetPath.substring(1);
            }
            
            logger.info("华为云OBS移动文件: " + sourcePath + " → " + targetPath);
            
            String bucketName = storageConfig.getObs().getBucketName();
            ObsClient client = getObsClient();
            
            // 检查源文件是否存在
            if (!fileExists(sourcePath)) {
                logger.warning("华为云OBS源文件不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标文件是否已存在
            if (fileExists(targetPath)) {
                logger.warning("华为云OBS目标文件已存在: " + targetPath);
                return false;
            }
            
            // 复制文件到新位置
            client.copyObject(bucketName, sourcePath, bucketName, targetPath);
            
            // 删除原文件
            DeleteObjectRequest deleteRequest = new DeleteObjectRequest();
            deleteRequest.setBucketName(bucketName);
            deleteRequest.setObjectKey(sourcePath);
            client.deleteObject(deleteRequest);
            
            logger.info("华为云OBS文件移动成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (ObsException e) {
            logger.severe("华为云OBS文件移动失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS文件移动异常: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean moveDirectory(String sourcePath, String targetPath) {
        try {
            // 确保路径不以/开头，但以/结尾
            if (sourcePath.startsWith("/")) {
                sourcePath = sourcePath.substring(1);
            }
            if (targetPath.startsWith("/")) {
                targetPath = targetPath.substring(1);
            }
            if (!sourcePath.endsWith("/")) {
                sourcePath += "/";
            }
            if (!targetPath.endsWith("/")) {
                targetPath += "/";
            }
            
            logger.info("华为云OBS移动目录: " + sourcePath + " → " + targetPath);
            
            String bucketName = storageConfig.getObs().getBucketName();
            ObsClient client = getObsClient();
            
            // 检查源目录是否存在
            if (!directoryExists(sourcePath)) {
                logger.warning("华为云OBS源目录不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标目录是否已存在
            if (directoryExists(targetPath)) {
                logger.warning("华为云OBS目标目录已存在: " + targetPath);
                return false;
            }
            
            // 列出源目录下的所有对象
            ListObjectsRequest listRequest = new ListObjectsRequest(bucketName);
            listRequest.setPrefix(sourcePath);
            ObjectListing objectListing = client.listObjects(listRequest);
            
            // 复制所有对象到新目录
            for (com.obs.services.model.ObsObject obsObject : objectListing.getObjects()) {
                String oldObjectPath = obsObject.getObjectKey();
                String newObjectPath = oldObjectPath.replace(sourcePath, targetPath);
                
                // 复制对象
                client.copyObject(bucketName, oldObjectPath, bucketName, newObjectPath);
                
                // 删除原对象
                DeleteObjectRequest deleteRequest = new DeleteObjectRequest();
                deleteRequest.setBucketName(bucketName);
                deleteRequest.setObjectKey(oldObjectPath);
                client.deleteObject(deleteRequest);
            }
            
            logger.info("华为云OBS目录移动成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (ObsException e) {
            logger.severe("华为云OBS目录移动失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS目录移动异常: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean copyFile(String sourcePath, String targetPath) {
        try {
            // 确保路径不以/开头
            if (sourcePath.startsWith("/")) {
                sourcePath = sourcePath.substring(1);
            }
            if (targetPath.startsWith("/")) {
                targetPath = targetPath.substring(1);
            }
            
            logger.info("华为云OBS复制文件: " + sourcePath + " → " + targetPath);
            
            String bucketName = storageConfig.getObs().getBucketName();
            ObsClient client = getObsClient();
            
            // 检查源文件是否存在
            if (!fileExists(sourcePath)) {
                logger.warning("华为云OBS源文件不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标文件是否已存在
            if (fileExists(targetPath)) {
                logger.warning("华为云OBS目标文件已存在: " + targetPath);
                return false;
            }
            
            // 复制文件到新位置
            client.copyObject(bucketName, sourcePath, bucketName, targetPath);
            
            logger.info("华为云OBS文件复制成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (ObsException e) {
            logger.severe("华为云OBS文件复制失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS文件复制异常: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean copyDirectory(String sourcePath, String targetPath) {
        try {
            // 确保路径不以/开头，但以/结尾
            if (sourcePath.startsWith("/")) {
                sourcePath = sourcePath.substring(1);
            }
            if (targetPath.startsWith("/")) {
                targetPath = targetPath.substring(1);
            }
            if (!sourcePath.endsWith("/")) {
                sourcePath += "/";
            }
            if (!targetPath.endsWith("/")) {
                targetPath += "/";
            }
            
            logger.info("华为云OBS复制目录: " + sourcePath + " → " + targetPath);
            
            String bucketName = storageConfig.getObs().getBucketName();
            ObsClient client = getObsClient();
            
            // 检查源目录是否存在
            if (!directoryExists(sourcePath)) {
                logger.warning("华为云OBS源目录不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标目录是否已存在
            if (directoryExists(targetPath)) {
                logger.warning("华为云OBS目标目录已存在: " + targetPath);
                return false;
            }
            
            // 列出源目录下的所有对象
            ListObjectsRequest listRequest = new ListObjectsRequest(bucketName);
            listRequest.setPrefix(sourcePath);
            ObjectListing objectListing = client.listObjects(listRequest);
            
            // 复制所有对象到新目录
            for (com.obs.services.model.ObsObject obsObject : objectListing.getObjects()) {
                String oldObjectPath = obsObject.getObjectKey();
                String newObjectPath = oldObjectPath.replace(sourcePath, targetPath);
                
                // 复制对象
                client.copyObject(bucketName, oldObjectPath, bucketName, newObjectPath);
            }
            
            logger.info("华为云OBS目录复制成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (ObsException e) {
            logger.severe("华为云OBS目录复制失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        } catch (Exception e) {
            logger.severe("华为云OBS目录复制异常: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
            return false;
        }
    }

    @Override
    public InputStream downloadFile(String path) {
        try {
            // 确保路径不以/开头
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            
            logger.info("华为云OBS下载文件: " + path);
            
            ObsClient client = getObsClient();
            com.obs.services.model.ObsObject obsObject = client.getObject(storageConfig.getObs().getBucketName(), path);
            return obsObject.getObjectContent();
            
        } catch (ObsException e) {
            logger.severe("华为云OBS文件下载失败: " + path + ", 错误: " + e.getMessage());
            return null;
        } catch (Exception e) {
            logger.severe("华为云OBS文件下载异常: " + path + ", 错误: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Map<String, Object> getFileMetadata(String path) {
        try {
            // 确保路径不以/开头
            if (path.startsWith("/")) {
                path = path.substring(1);
            }
            
            logger.info("华为云OBS获取文件元数据: " + path);
            
            ObsClient client = getObsClient();
            com.obs.services.model.ObjectMetadata metadata = client.getObjectMetadata(storageConfig.getObs().getBucketName(), path);
            
            Map<String, Object> result = new HashMap<>();
            result.put("size", metadata.getContentLength());
            result.put("contentType", metadata.getContentType());
            result.put("lastModified", metadata.getLastModified());
            result.put("etag", metadata.getEtag());
            
            return result;
            
        } catch (ObsException e) {
            logger.severe("华为云OBS获取文件元数据失败: " + path + ", 错误: " + e.getMessage());
            return null;
        } catch (Exception e) {
            logger.severe("华为云OBS获取文件元数据异常: " + path + ", 错误: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public String generateStorageId() {
        return UUID.randomUUID().toString();
    }
    
    @Override
    public String generateStorageId(String fileName) {
        // 去掉文件扩展名，只保留文件名部分
        String nameWithoutExt = fileName;
        if (fileName != null && fileName.lastIndexOf(".") > 0) {
            nameWithoutExt = fileName.substring(0, fileName.lastIndexOf("."));
        }
        
        // 处理文件名，移除特殊字符，只保留字母、数字、中文、下划线、连字符、括号
        String cleanFileName = nameWithoutExt.replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fa5_\\-\\(\\)]", "_");
        // 生成时间戳格式：yyyyMMddHHmmss
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return cleanFileName + "_" + timestamp;
    }
    
    @Override
    public String generateNewStorageId(String existingStorageId) {
        if (existingStorageId == null || existingStorageId.isEmpty()) {
            return UUID.randomUUID().toString();
        }
        
        // 检查是否已经有-(数字)后缀
        if (existingStorageId.matches(".*-\\(\\d+\\)$")) {
            // 提取数字并递增
            int lastParenIndex = existingStorageId.lastIndexOf("(");
            int closeParenIndex = existingStorageId.lastIndexOf(")");
            if (lastParenIndex > 0 && closeParenIndex > lastParenIndex) {
                try {
                    String numberStr = existingStorageId.substring(lastParenIndex + 1, closeParenIndex);
                    int number = Integer.parseInt(numberStr);
                    String baseId = existingStorageId.substring(0, lastParenIndex);
                    return baseId + "-(" + (number + 1) + ")";
                } catch (NumberFormatException e) {
                    // 如果解析失败，添加-(2)
                    return existingStorageId + "-(2)";
                }
            }
        }
        
        // 如果没有-(数字)后缀，添加-(2)
        return existingStorageId + "-(2)";
    }
    
    @Override
    public String generateStoragePath(String storageId, String fileName, String resourceLibraryType) {
        // 生成基于存储ID的层次化路径：resourceLibraryType/storageId前两位/storageId/fileName
        String prefix = storageId.length() >= 2 ? storageId.substring(0, 2) : "00";
        return resourceLibraryType + "/" + prefix + "/" + storageId + "/" + fileName;
    }
    
    
    @Override
    public String generateFolderStoragePath(String storageId, String folderName, String resourceLibraryType) {
        // 生成基于存储ID的文件夹路径：resourceLibraryType/storageId前两位/storageId/
        String prefix = storageId.length() >= 2 ? storageId.substring(0, 2) : "00";
        return resourceLibraryType + "/" + prefix + "/" + storageId + "/";
    }
    
    @Override
    public String getStorageType() {
        return "obs";
    }
    
    @Override
    public boolean uploadFileByStorageId(String storageId, String fileName, String resourceLibraryType, InputStream inputStream, String contentType) {
        String path = generateStoragePath(storageId, fileName, resourceLibraryType);
        return uploadFile(path, inputStream, contentType);
    }
    
    @Override
    public String getFileUrlByStorageId(String storageId, String fileName, String resourceLibraryType) {
        String path = generateStoragePath(storageId, fileName, resourceLibraryType);
        return getFileUrl(path);
    }
    
    @Override
    public boolean deleteFileByStorageId(String storageId, String fileName, String resourceLibraryType) {
        String path = generateStoragePath(storageId, fileName, resourceLibraryType);
        return deleteFile(path);
    }
    
    @Override
    public boolean moveFileByStorageId(String sourceStorageId, String targetStorageId, String fileName, 
                                      String sourceResourceLibraryType, String targetResourceLibraryType) {
        String sourcePath = generateStoragePath(sourceStorageId, fileName, sourceResourceLibraryType);
        String targetPath = generateStoragePath(targetStorageId, fileName, targetResourceLibraryType);
        return moveFile(sourcePath, targetPath);
    }
    
    @Override
    public boolean copyFileByStorageId(String sourceStorageId, String targetStorageId, String fileName, 
                                      String sourceResourceLibraryType, String targetResourceLibraryType) {
        String sourcePath = generateStoragePath(sourceStorageId, fileName, sourceResourceLibraryType);
        String targetPath = generateStoragePath(targetStorageId, fileName, targetResourceLibraryType);
        return copyFile(sourcePath, targetPath);
    }
} 