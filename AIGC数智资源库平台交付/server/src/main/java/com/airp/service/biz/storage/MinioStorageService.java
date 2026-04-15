package com.airp.service.biz.storage;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Bucket;
import io.minio.messages.Item;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.airp.config.StorageConfig;

import io.minio.errors.ErrorResponseException;

/**
 * MinioStorageService
 * 
 * <p>MinIO 文件存储服务实现（参考 MinioDirectoryCreator），提供目录/文件的创建、删除、移动/复制、下载、预签名URL与元数据获取等能力。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/16
 */
@Service("minioStorageService")
public class MinioStorageService implements IFileStorageService {
    
    private static final Logger logger = Logger.getLogger(MinioStorageService.class.getName());
    
    @Autowired
    private StorageConfig storageConfig;
    
    private MinioClient minioClient;
    private String lastEndpoint; // 记录上次的endpoint，用于检测配置变更
    
    /**
     * 获取MinIO客户端（支持配置变更后自动重新初始化）
     */
    private MinioClient getMinioClient() {
        StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
        
        if (minioConfig == null) {
            logger.severe("MinIO配置为空！");
            throw new RuntimeException("MinIO配置为空");
        }
        
        String currentEndpoint = minioConfig.getEndpoint();
        
        // 如果客户端未初始化，或者endpoint配置已变更，则重新初始化
        if (minioClient == null || !currentEndpoint.equals(lastEndpoint)) {
            synchronized (this) {
                // 双重检查，避免并发重复初始化
                if (minioClient == null || !currentEndpoint.equals(lastEndpoint)) {
                    try {
                        logger.info("开始初始化MinIO客户端...");
                        logger.info("MinIO配置信息 - endpoint: " + currentEndpoint + 
                                   ", bucket: " + minioConfig.getBucketName() + 
                                   ", secure: " + minioConfig.isSecure());
                        
                        String endpointUrl = currentEndpoint;
                        logger.info("使用 Path-Style 访问模式（endpoint: " + endpointUrl + ")");

                        minioClient = MinioClient.builder()
                                .endpoint(endpointUrl)
                                .credentials(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                                .build();
                        
                        logger.info("MinIO客户端创建成功，开始检查bucket...");

                        // 先测试列出所有bucket
                        List<Bucket> buckets = minioClient.listBuckets();
                        logger.info(String.format("可访问的buckets: %d", buckets.size()));
                        for (Bucket bucket : buckets) {
                            logger.info(String.format("Bucket: %s", bucket.name()));
                        }

                        // 检查并创建bucket
//                        if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(minioConfig.getBucketName()).build())) {
//                            logger.info("Bucket不存在，开始创建: " + minioConfig.getBucketName());
//                            minioClient.makeBucket(MakeBucketArgs.builder().bucket(minioConfig.getBucketName()).build());
//                            logger.info("MinIO bucket创建成功: " + minioConfig.getBucketName());
//                        } else {
//                            logger.info("Bucket已存在: " + minioConfig.getBucketName());
//                        }

                        boolean bucketExists = false;
                        String targetBucketName = minioConfig.getBucketName();
                        // 检查桶是否存在：现有桶数不为0且包含目标桶名
                        if (buckets != null && !buckets.isEmpty()) {
                            bucketExists = buckets.stream()
                                    .anyMatch(bucket -> targetBucketName.equals(bucket.name()));
                            logger.info(String.format("bucket %s 存在: %s", targetBucketName, bucketExists));
                        } else {
                            logger.info(String.format("MinIO中没有找到任何buckets，桶 %s 不存在", targetBucketName));
                        }

                        if (!bucketExists) {
                            try {
                                logger.info(String.format("Bucket不存在，开始创建: %s", targetBucketName));
                                minioClient.makeBucket(MakeBucketArgs.builder().bucket(targetBucketName).build());
                                logger.info(String.format("MinIO bucket创建成功: %s", targetBucketName));
                            } catch (Exception e) {
                                logger.info(String.format("创建bucket失败: %s", e.getMessage()));
                                // 如果创建失败，可能是并发创建或其他问题，但继续执行
                                logger.info("创建bucket失败，但继续执行程序");
                            }
                        } else {
                            logger.info(String.format("Bucket已存在: %s", targetBucketName));
                        }

                        lastEndpoint = currentEndpoint;
                        logger.info("MinIO客户端初始化成功，endpoint: " + currentEndpoint);
                    } catch (Exception e) {
                        logger.severe("MinIO客户端初始化失败: " + e.getMessage());
                        e.printStackTrace();
                        // 重置客户端，下次重试
                        minioClient = null;
                        lastEndpoint = null;
                        throw new RuntimeException("MinIO客户端初始化失败: " + e.getMessage(), e);
                    }
                }
            }
        }
        return minioClient;
    }
    
    /**
     * 重置MinIO客户端（用于配置变更后强制重新初始化）
     */
    public void resetMinioClient() {
        synchronized (this) {
            minioClient = null;
            lastEndpoint = null;
            logger.info("MinIO客户端已重置，下次调用时将重新初始化");
        }
    }
    
    @Override
    public boolean createDirectory(String path) {
        try {
            // 确保路径不以/开头，但以/结尾（MinIO 8.5.7 支持以/结尾的目录对象）
            if (path.startsWith("/")) {
                path = path.substring(1); // 移除开头的/
            }
            if (!path.endsWith("/")) {
                path += "/"; // 确保以/结尾
            }
            
            logger.info("开始创建MinIO目录: " + path);
            long startTime = System.currentTimeMillis();
            
            StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
            MinioClient client = getMinioClient();
            
            // 参考 MinioDirectoryCreator.java 的成功实现
            // 创建目录对象（空对象，以/结尾）
            ByteArrayInputStream emptyStream = new ByteArrayInputStream(new byte[0]);
            
            client.putObject(
                PutObjectArgs.builder()
                    .bucket(minioConfig.getBucketName())
                    .object(path)  // 目录路径作为对象名，以/结尾
                    .stream(emptyStream, 0, -1)
                    .build()
            );
            
            emptyStream.close();
            
            long endTime = System.currentTimeMillis();
            logger.info("MinIO目录创建成功: " + path + ", 耗时: " + (endTime - startTime) + "ms");
            return true;
            
        } catch (Exception e) {
            logger.severe("MinIO目录创建失败: " + path + ", 错误: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    @Override
    public boolean deleteDirectory(String path) {
        try {
            // 确保路径不以/开头，但以/结尾
            if (path.startsWith("/")) {
                path = path.substring(1); // 移除开头的/
            }
            if (!path.endsWith("/")) {
                path += "/"; // 确保以/结尾
            }
            
            logger.info("开始删除MinIO目录: " + path);
            
            // 删除MinIO中的目录对象
            MinioClient client = getMinioClient();
            client.removeObject(RemoveObjectArgs.builder()
                .bucket(storageConfig.getMinio().getBucketName())
                .object(path)
                .build());
            
            logger.info("MinIO目录删除成功: " + path);
            return true;
        } catch (Exception e) {
            logger.severe("MinIO目录删除失败: " + path + ", 错误: " + e.getMessage());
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
            
            MinioClient client = getMinioClient();
            client.putObject(PutObjectArgs.builder()
                .bucket(storageConfig.getMinio().getBucketName())
                .object(path)
                .stream(inputStream, -1, 10485760) // 10MB 分片大小
                .contentType(contentType)
                .build());
            
            logger.info("MinIO文件上传成功: " + path);
            return true;
        } catch (Exception e) {
            logger.severe("MinIO文件上传失败: " + path + ", 错误: " + e.getMessage());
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
            
            MinioClient client = getMinioClient();
            client.removeObject(RemoveObjectArgs.builder()
                .bucket(storageConfig.getMinio().getBucketName())
                .object(path)
                .build());
            
            logger.info("MinIO文件删除成功: " + path);
            return true;
        } catch (Exception e) {
            logger.severe("MinIO文件删除失败: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public boolean fileExists(String path) {
        String normalizedPath = normalizePath(path, false);
        return getExactObject(normalizedPath) != null;
    }
    
    @Override
    public boolean directoryExists(String path) {
        // 改用列举对象的方式判断目录是否存在，避免对“目录对象”执行 HEAD 导致 AccessDenied
        try {
            String normalizedPath = normalizePath(path, true);
            Iterable<Result<Item>> results = listObjects(normalizedPath, false, 1);

            for (Result<Item> item : results) {
                Item obj = item.get();
                if (obj != null && obj.objectName() != null) {
                    logger.info("MinIO目录存在: " + normalizedPath);
                    return true;
                }
            }

            logger.info("MinIO目录不存在: " + normalizedPath);
            return false;
        } catch (Exception e) {
            logger.warning("通过列举对象检查目录失败: " + path + ", 错误: " + e.getMessage());
            return false;
        }
    }
    
    @Override
    public String getFileUrl(String path) {
        return generatePresignedUrl(path, Method.GET, null);
    }

    /**
     * 生成用于上传的预签名URL（PUT）
     *
     * <p>当前仅用于前端直传OSS的场景，未通过接口暴露在 {@link com.airp.service.biz.storage.IFileStorageService} 中，避免大范围改动。</p>
     *
     * @param path         对象路径
     * @param contentType  文件MIME类型（可选，用于将来扩展 Header 条件）
     * @param expirySeconds 有效期（秒），为空时使用默认配置
     * @return 预签名上传URL
     */
    public String generateUploadPresignedUrl(String path, String contentType, Integer expirySeconds) {
        // 目前 MinIO Java SDK 在预签名URL中对 Content-Type 的绑定支持有限，这里仅预留参数位，后续如需绑定可在此扩展。
        return generatePresignedUrl(path, Method.PUT, expirySeconds);
    }

    /**
     * 内部通用预签名URL生成方法
     */
    private String generatePresignedUrl(String path, Method method, Integer customExpirySeconds) {
        try {
            // 确保路径不以/开头
            if (path.startsWith("/")) {
                path = path.substring(1);
            }

            // 生成预签名URL，有效期从配置或入参中读取
            // MinIO的expiry参数限制：最小1秒，最大7天（604800秒）
            MinioClient client = getMinioClient();
            StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
            int expirySeconds = customExpirySeconds != null
                    ? customExpirySeconds
                    : (minioConfig.getUrlExpirationSeconds() != null
                        ? minioConfig.getUrlExpirationSeconds()
                        : 604800); // 默认7天（MinIO最大限制）

            // 限制expiry在有效范围内：1秒到7天
            final int MIN_EXPIRY = 1;
            // 7天 = 7 * 24 * 60 * 60
            final int MAX_EXPIRY = 604800;
            if (expirySeconds < MIN_EXPIRY) {
                expirySeconds = MIN_EXPIRY;
            } else if (expirySeconds > MAX_EXPIRY) {
                logger.warning("MinIO URL有效期超过最大值7天，已自动调整为7天。配置值: " + expirySeconds);
                expirySeconds = MAX_EXPIRY;
            }

            logger.info("生成预签名URL - method: " + method +
                    ", bucket: " + minioConfig.getBucketName() +
                    ", object: " + path +
                    ", expiry: " + expirySeconds + "秒");

            String presignedUrl = client.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(method)
                            .bucket(minioConfig.getBucketName())
                            .object(path)
                            .expiry(expirySeconds)
                            .build()
            );

            logger.info("预签名URL生成成功: " + presignedUrl);
            return presignedUrl;

        } catch (Exception e) {
            logger.severe("MinIO生成预签名URL失败: path=" + path +
                    ", method=" + method +
                    ", endpoint=" + (storageConfig.getMinio() != null ? storageConfig.getMinio().getEndpoint() : "null") +
                    ", error=" + e.getMessage());
            e.printStackTrace();
            // 如果是连接相关错误，尝试重置客户端
            if (e.getMessage() != null &&
                    (e.getMessage().contains("Connection") ||
                            e.getMessage().contains("connect") ||
                            e.getMessage().contains("SSL") ||
                            e.getMessage().contains("certificate"))) {
                logger.warning("检测到连接错误，重置MinIO客户端");
                resetMinioClient();
            }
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
            
            logger.info("MinIO移动文件: " + sourcePath + " → " + targetPath);
            
            MinioClient client = getMinioClient();
            String bucketName = storageConfig.getMinio().getBucketName();
            
            // 检查源文件是否存在
            if (!fileExists(sourcePath)) {
                logger.warning("MinIO源文件不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标文件是否已存在
            if (fileExists(targetPath)) {
                logger.warning("MinIO目标文件已存在: " + targetPath);
                return false;
            }
            
            // 复制文件到新位置
            client.copyObject(CopyObjectArgs.builder()
                .bucket(bucketName)
                .object(targetPath)
                .source(CopySource.builder()
                    .bucket(bucketName)
                    .object(sourcePath)
                    .build())
                .build());
            
            // 删除原文件
            client.removeObject(RemoveObjectArgs.builder()
                .bucket(bucketName)
                .object(sourcePath)
                .build());
            
            logger.info("MinIO文件移动成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (Exception e) {
            logger.severe("MinIO文件移动失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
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
            
            logger.info("MinIO移动目录: " + sourcePath + " → " + targetPath);
            
            MinioClient client = getMinioClient();
            String bucketName = storageConfig.getMinio().getBucketName();
            
            // 检查源目录是否存在
            if (!directoryExists(sourcePath)) {
                logger.warning("MinIO源目录不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标目录是否已存在
            if (directoryExists(targetPath)) {
                logger.warning("MinIO目标目录已存在: " + targetPath);
                return false;
            }
            
            // 列出源目录下的所有对象
            Iterable<Result<Item>> objects = client.listObjects(
                ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .prefix(sourcePath)
                    .recursive(true)
                    .build()
            );
            
            // 复制所有对象到新目录
            for (Result<Item> item : objects) {
                String oldObjectPath = item.get().objectName();
                String newObjectPath = oldObjectPath.replace(sourcePath, targetPath);
                
                // 复制对象
                client.copyObject(CopyObjectArgs.builder()
                    .bucket(bucketName)
                    .object(newObjectPath)
                    .source(CopySource.builder()
                        .bucket(bucketName)
                        .object(oldObjectPath)
                        .build())
                    .build());
                
                // 删除原对象
                client.removeObject(RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(oldObjectPath)
                    .build());
            }
            
            logger.info("MinIO目录移动成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (Exception e) {
            logger.severe("MinIO目录移动失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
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
            
            logger.info("MinIO复制文件: " + sourcePath + " → " + targetPath);
            
            MinioClient client = getMinioClient();
            String bucketName = storageConfig.getMinio().getBucketName();
            
            // 检查源文件是否存在
            if (!fileExists(sourcePath)) {
                logger.warning("MinIO源文件不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标文件是否已存在
            if (fileExists(targetPath)) {
                logger.warning("MinIO目标文件已存在: " + targetPath);
                return false;
            }
            
            // 复制文件到新位置
            client.copyObject(CopyObjectArgs.builder()
                .bucket(bucketName)
                .object(targetPath)
                .source(CopySource.builder()
                    .bucket(bucketName)
                    .object(sourcePath)
                    .build())
                .build());
            
            logger.info("MinIO文件复制成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (Exception e) {
            logger.severe("MinIO文件复制失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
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
            
            logger.info("MinIO复制目录: " + sourcePath + " → " + targetPath);
            
            MinioClient client = getMinioClient();
            String bucketName = storageConfig.getMinio().getBucketName();
            
            // 检查源目录是否存在
            if (!directoryExists(sourcePath)) {
                logger.warning("MinIO源目录不存在: " + sourcePath);
                return false;
            }
            
            // 检查目标目录是否已存在
            if (directoryExists(targetPath)) {
                logger.warning("MinIO目标目录已存在: " + targetPath);
                return false;
            }
            
            // 列出源目录下的所有对象
            Iterable<Result<Item>> objects = client.listObjects(
                ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .prefix(sourcePath)
                    .recursive(true)
                    .build()
            );
            
            // 复制所有对象到新目录
            for (Result<Item> item : objects) {
                String oldObjectPath = item.get().objectName();
                String newObjectPath = oldObjectPath.replace(sourcePath, targetPath);
                
                // 复制对象
                client.copyObject(CopyObjectArgs.builder()
                    .bucket(bucketName)
                    .object(newObjectPath)
                    .source(CopySource.builder()
                        .bucket(bucketName)
                        .object(oldObjectPath)
                        .build())
                    .build());
            }
            
            logger.info("MinIO目录复制成功: " + sourcePath + " → " + targetPath);
            return true;
            
        } catch (Exception e) {
            logger.severe("MinIO目录复制失败: " + sourcePath + " → " + targetPath + ", 错误: " + e.getMessage());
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
            
            logger.info("MinIO下载文件: " + path);
            
            MinioClient client = getMinioClient();
            return client.getObject(GetObjectArgs.builder()
                .bucket(storageConfig.getMinio().getBucketName())
                .object(path)
                .build());
            
        } catch (Exception e) {
            logger.severe("MinIO文件下载失败: " + path + ", 错误: " + e.getMessage());
            return null;
        }
    }
    
    @Override
    public Map<String, Object> getFileMetadata(String path) {
        try {
            // 确保路径不以/开头
            String normalizedPath = normalizePath(path, false);
            
            logger.info("MinIO获取文件元数据: " + normalizedPath);
            
            Item obj = getExactObject(normalizedPath);
            if (obj != null) {
                Map<String, Object> metadata = new HashMap<>();
                metadata.put("size", obj.size());
                metadata.put("lastModified", obj.lastModified());
                metadata.put("etag", obj.etag());
                metadata.put("contentType", null);
                return metadata;
            }

            logger.warning("MinIO文件不存在，无法获取元数据: " + normalizedPath);
            return null;
            
        } catch (Exception e) {
            logger.severe("MinIO获取文件元数据失败: " + path + ", 错误: " + e.getMessage());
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
        return "minio";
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

    /**
     * 规范化对象存储路径
     */
    private String normalizePath(String path, boolean ensureTrailingSlash) {
        String normalized = path == null ? "" : path;
        if (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        if (ensureTrailingSlash && !normalized.endsWith("/")) {
            normalized += "/";
        }
        return normalized;
    }

    /**
     * 包装 MinIO listObjects 调用
     */
    private Iterable<Result<Item>> listObjects(String prefix, boolean recursive, int maxKeys) throws Exception {
        return getMinioClient().listObjects(
                ListObjectsArgs.builder()
                        .bucket(storageConfig.getMinio().getBucketName())
                        .prefix(prefix)
                        .recursive(recursive)
                        .maxKeys(maxKeys)
                        .build()
        );
    }

    /**
     * 获取与 objectName 完全匹配的对象
     */
    private Item getExactObject(String objectName) {
        try {
            Iterable<Result<Item>> results = listObjects(objectName, false, 1);
            for (Result<Item> result : results) {
                Item obj = result.get();
                if (obj != null && objectName.equals(obj.objectName())) {
                    return obj;
                }
            }
        } catch (Exception e) {
            logger.warning("列举 MinIO 对象失败: " + objectName + ", 错误: " + e.getMessage());
        }
        return null;
    }

} 