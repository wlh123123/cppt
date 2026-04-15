package com.airp.service.biz.upload;

import com.airp.config.StorageConfig;
import com.airp.model.dto.request.upload.DirectOssMultipartChunkUrlRequest;
import com.airp.model.dto.request.upload.DirectOssMultipartCompleteRequest;
import com.airp.model.dto.request.upload.DirectOssMultipartInitRequest;
import com.airp.model.dto.response.upload.DirectOssMultipartChunkUrlResponse;
import com.airp.model.dto.response.upload.DirectOssMultipartCompleteResponse;
import com.airp.model.dto.response.upload.DirectOssMultipartInitResponse;
import com.airp.mapper.direct.DirectResourceFolderMapper;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.HuaweiObsStorageService;
import com.airp.service.biz.storage.IFileStorageService;
import com.airp.service.biz.storage.MinioStorageService;
import io.minio.*;
import io.minio.errors.MinioException;
import io.minio.http.Method;
import io.minio.messages.Part;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.model.CreateMultipartUploadResponse;
import software.amazon.awssdk.services.s3.model.ListMultipartUploadsResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedUploadPartRequest;
import software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * DirectOssMultipartService
 *
 * <p>预签名URL分片上传服务，支持前端分片上传大文件到OSS。</p>
 */
@Service
public class DirectOssMultipartService {

    private static final Logger logger = Logger.getLogger(DirectOssMultipartService.class.getName());

    /**
     * 默认分片大小：5MB
     */
    private static final long DEFAULT_CHUNK_SIZE = 5 * 1024 * 1024L;

    /**
     * 分片上传任务缓存（生产环境建议使用Redis）
     * Key: uploadId, Value: MultipartUploadTask
     */
    private final Map<String, MultipartUploadTask> uploadTasks = new ConcurrentHashMap<>();

    @Autowired
    private FileStorageServiceFactory storageFactory;

    @Autowired
    private StorageConfig storageConfig;

    @Autowired(required = false)
    private DirectResourceFolderMapper resourceFolderMapper;

    /**
     * AWS S3客户端（用于MinIO的Multipart Upload）
     */
    private S3Client s3Client;
    private S3Presigner s3Presigner;

    /**
     * 初始化分片上传
     */
    public DirectOssMultipartInitResponse initMultipartUpload(DirectOssMultipartInitRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        if (request.getFileSize() == null || request.getFileSize() <= 0) {
            throw new IllegalArgumentException("文件大小必须大于0");
        }

        String originalFileName = StringUtils.defaultIfBlank(request.getFileName(), "file");
        String contentType = StringUtils.defaultIfBlank(request.getContentType(), "application/octet-stream");
        long fileSize = request.getFileSize();
        long chunkSize = request.getChunkSize() != null && request.getChunkSize() > 0
                ? request.getChunkSize()
                : DEFAULT_CHUNK_SIZE;

        // 计算总分片数
        int totalChunks = (int) Math.ceil((double) fileSize / chunkSize);

        // 生成存储ID和路径
        IFileStorageService storage = storageFactory.getStorageService();
        
        // 获取文件扩展名（包含点号）
        String fileExtension = getFileExtension(originalFileName);
        
        // 生成存储ID：文件名_时间戳格式（与uploadFile保持一致）
        String baseStorageId = storage.generateStorageId(originalFileName);
        // 存储ID包含扩展名，与uploadFile保持一致
        String storageId = baseStorageId + fileExtension;
        
        logger.info("分片上传初始化 - 文件名处理: originalFileName=" + originalFileName + 
                ", baseStorageId=" + baseStorageId + 
                ", fileExtension=" + fileExtension + 
                ", storageId=" + storageId);
        
        // 构建存储路径：根据业务类型和文件夹信息（使用storageId）
        String storagePath = buildStoragePath(request, storageId, storage);
        
        logger.info("分片上传初始化 - 存储路径构建: storagePath=" + storagePath + 
                ", storageId=" + storageId + ", 路径最后部分应该是storageId");

        // 生成上传任务ID（用于内部管理）
        String taskId = UUID.randomUUID().toString();

        // 创建上传任务
        MultipartUploadTask task = new MultipartUploadTask();
        task.setTaskId(taskId);
        task.setStoragePath(storagePath);
        task.setStorageId(storageId);
        task.setFileName(originalFileName);
        task.setFileSize(fileSize);
        task.setContentType(contentType);
        task.setTotalChunks(totalChunks);
        task.setChunkSize(chunkSize);
        task.setBusinessType(request.getBusinessType());
        task.setBusinessId(request.getBusinessId());
        task.setFolderId(request.getFolderId());
        task.setCreatedAt(Instant.now().getEpochSecond());
        task.setChunkPaths(new HashMap<>()); // 存储每个分片的临时路径
        task.setPartEtags(new HashMap<>()); // 存储每个分片的etag

        // 如果是MinIO，使用AWS SDK创建Multipart Upload获取真正的uploadId
        String storageType = storageFactory.getCurrentStorageType();
        if ("minio".equalsIgnoreCase(storageType)) {
            String minioUploadId = createMinioMultipartUploadWithAwsSdk(storagePath, contentType);
            task.setMinioUploadId(minioUploadId);
            logger.info("MinIO Multipart Upload初始化成功: taskId=" + taskId + ", minioUploadId=" + minioUploadId);
        }

        // 保存任务（使用taskId作为key）
        uploadTasks.put(taskId, task);

        // 计算过期时间
        long expirySeconds = resolveExpirySeconds();

        DirectOssMultipartInitResponse response = new DirectOssMultipartInitResponse();
        response.setUploadId(taskId); // 返回taskId给前端
        response.setStoragePath(storagePath);
        response.setStorageId(storageId);
        response.setTotalChunks(totalChunks);
        response.setChunkSize(chunkSize);
        response.setExpirySeconds(expirySeconds);

        logger.info("分片上传初始化成功: taskId=" + taskId + ", totalChunks=" + totalChunks + ", storagePath=" + storagePath);

        return response;
    }

    /**
     * 获取分片预签名URL
     */
    public DirectOssMultipartChunkUrlResponse getChunkPresignedUrl(DirectOssMultipartChunkUrlRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }

        String taskId = request.getUploadId(); // 实际上是taskId
        Integer chunkIndex = request.getChunkIndex();

        // 获取上传任务
        MultipartUploadTask task = uploadTasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("上传任务不存在或已过期: " + taskId);
        }

        if (chunkIndex < 0 || chunkIndex >= task.getTotalChunks()) {
            throw new IllegalArgumentException("分片索引超出范围: " + chunkIndex + ", 总分片数: " + task.getTotalChunks());
        }

        String storageType = storageFactory.getCurrentStorageType();
        String uploadUrl;
        int partNumber = chunkIndex + 1; // MinIO的partNumber从1开始

        if ("minio".equalsIgnoreCase(storageType) && task.getMinioUploadId() != null) {
            // 使用AWS SDK生成预签名URL
            uploadUrl = generateMinioUploadPartPresignedUrlWithAwsSdk(
                    task.getStoragePath(),
                    task.getMinioUploadId(),
                    partNumber
            );
        } else {
            // 兼容旧方式：生成分片临时路径
        String chunkPath = task.getStoragePath() + ".chunk." + chunkIndex;
            uploadUrl = generateChunkPresignedUrl(chunkPath, task.getContentType());
            task.getChunkPaths().put(chunkIndex, chunkPath);
        }

        if (uploadUrl == null) {
            throw new RuntimeException("生成分片预签名URL失败");
        }

        long expirySeconds = resolveExpirySeconds();
        long expireAt = Instant.now().getEpochSecond() + expirySeconds;

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", task.getContentType());

        DirectOssMultipartChunkUrlResponse response = new DirectOssMultipartChunkUrlResponse();
        response.setUploadUrl(uploadUrl);
        response.setHttpMethod("PUT");
        response.setHeaders(headers);
        response.setPartNumber(partNumber);
        if (task.getChunkPaths().containsKey(chunkIndex)) {
            response.setChunkPath(task.getChunkPaths().get(chunkIndex));
        }
        response.setExpireTime(expireAt);

        return response;
    }

    /**
     * 完成分片上传（合并所有分片）
     * 
     * <p>仅支持新方式：使用MinIO的Multipart Upload API完成合并</p>
     * <p>旧方式（流式合并）已废弃，不再支持</p>
     */
    public DirectOssMultipartCompleteResponse completeMultipartUpload(DirectOssMultipartCompleteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }

        String taskId = request.getUploadId(); // 实际上是taskId
        List<com.airp.model.dto.request.upload.MultipartPart> parts = request.getParts();

        // 验证parts必须提供且不为空
        if (parts == null || parts.isEmpty()) {
            throw new IllegalArgumentException("分片信息列表不能为空，必须提供parts字段（包含partNumber和etag）");
        }

        // 获取上传任务
        MultipartUploadTask task = uploadTasks.get(taskId);
        if (task == null) {
            throw new IllegalArgumentException("上传任务不存在或已过期: " + taskId);
        }

        String storageType = storageFactory.getCurrentStorageType();
        
        // 仅支持MinIO的Multipart Upload API
        if (!"minio".equalsIgnoreCase(storageType)) {
            throw new UnsupportedOperationException("当前仅支持MinIO存储，存储类型: " + storageType);
        }
        
        if (task.getMinioUploadId() == null) {
            throw new IllegalStateException("上传任务未初始化MinIO Multipart Upload，请使用新方式初始化上传");
        }

        try {
            // 使用MinIO的Multipart Upload API完成合并
            boolean success = completeMinioMultipartUpload(task, parts);
            
            if (!success) {
                throw new RuntimeException("合并分片失败");
            }

            // 获取最终文件URL
            IFileStorageService storage = storageFactory.getStorageService();
            String fileUrl = storage.getFileUrl(task.getStoragePath());

            DirectOssMultipartCompleteResponse response = new DirectOssMultipartCompleteResponse();
            response.setStoragePath(task.getStoragePath());
            response.setStorageId(task.getStorageId());
            response.setFileUrl(fileUrl);
            response.setSuccess(true);
            response.setMessage("分片上传完成");

            // 清理任务（可选：保留一段时间用于调试）
            // uploadTasks.remove(taskId);

            logger.info("分片上传完成: taskId=" + taskId + ", storagePath=" + task.getStoragePath());

            return response;

        } catch (Exception e) {
            logger.severe("完成分片上传失败: taskId=" + taskId + ", 错误: " + e.getMessage());
            e.printStackTrace();

            DirectOssMultipartCompleteResponse response = new DirectOssMultipartCompleteResponse();
            response.setSuccess(false);
            response.setMessage("合并分片失败: " + e.getMessage());
            return response;
        }
    }


    /**
     * 规范化路径（移除开头的/）
     */
    private String normalizePath(String path, boolean isDirectory) {
        if (path == null) {
            return "";
        }
        if (path.startsWith("/")) {
            path = path.substring(1);
        }
        if (isDirectory && !path.endsWith("/")) {
            path += "/";
        }
        return path;
    }

    /**
     * 使用AWS SDK创建MinIO Multipart Upload，获取真正的uploadId
     */
    private String createMinioMultipartUploadWithAwsSdk(String objectName, String contentType) {
        try {
            StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
            if (minioConfig == null) {
                throw new RuntimeException("MinIO配置为空");
            }

            S3Client client = getS3Client();
            String bucketName = minioConfig.getBucketName();
            String normalizedPath = normalizePath(objectName, false);

            CreateMultipartUploadRequest request = CreateMultipartUploadRequest.builder()
                    .bucket(bucketName)
                    .key(normalizedPath)
                    .contentType(contentType)
                    .build();

            CreateMultipartUploadResponse response = client.createMultipartUpload(request);
            String uploadId = response.uploadId();

            logger.info("使用AWS SDK创建MinIO Multipart Upload成功: objectName=" + normalizedPath + ", uploadId=" + uploadId);
            return uploadId;

        } catch (Exception e) {
            logger.severe("使用AWS SDK创建MinIO Multipart Upload失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("创建MinIO Multipart Upload失败: " + e.getMessage(), e);
        }
    }

    /**
     * 使用AWS SDK生成MinIO UploadPart预签名URL
     */
    private String generateMinioUploadPartPresignedUrlWithAwsSdk(String objectName, String uploadId, int partNumber) {
        try {
            StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
            if (minioConfig == null) {
                throw new RuntimeException("MinIO配置为空");
            }

            S3Presigner presigner = getS3Presigner();
            String bucketName = minioConfig.getBucketName();
            String normalizedPath = normalizePath(objectName, false);
            int expirySeconds = resolveMinioExpirySeconds();

            UploadPartRequest uploadPartRequest = UploadPartRequest.builder()
                    .bucket(bucketName)
                    .key(normalizedPath)
                    .uploadId(uploadId)
                    .partNumber(partNumber)
                    .build();

            PresignedUploadPartRequest presignedRequest = presigner.presignUploadPart(
                    UploadPartPresignRequest.builder()
                            .signatureDuration(Duration.ofSeconds(expirySeconds))
                            .uploadPartRequest(uploadPartRequest)
                            .build()
            );

            String presignedUrl = presignedRequest.url().toString();
            logger.info("使用AWS SDK生成MinIO UploadPart预签名URL成功: objectName=" + normalizedPath + 
                    ", uploadId=" + uploadId + ", partNumber=" + partNumber);
            return presignedUrl;

        } catch (Exception e) {
            logger.severe("使用AWS SDK生成MinIO UploadPart预签名URL失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("生成MinIO UploadPart预签名URL失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取AWS S3客户端（用于MinIO）
     */
    private S3Client getS3Client() {
        if (s3Client == null) {
            synchronized (this) {
                if (s3Client == null) {
                    StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
                    if (minioConfig == null) {
                        throw new RuntimeException("MinIO配置为空");
                    }

                    String endpoint = minioConfig.getEndpoint();
                    // 确保endpoint不以/结尾
                    if (endpoint.endsWith("/")) {
                        endpoint = endpoint.substring(0, endpoint.length() - 1);
                    }

                    // 解析endpoint URI
                    URI endpointUri = URI.create(endpoint);
                    logger.info("初始化AWS S3客户端: endpoint=" + endpoint + ", scheme=" + endpointUri.getScheme() + 
                            ", host=" + endpointUri.getHost() + ", port=" + endpointUri.getPort());

                    // 构建S3Client，确保使用路径风格
                    S3ClientBuilder builder = S3Client.builder()
                            .endpointOverride(endpointUri)
                            .credentialsProvider(StaticCredentialsProvider.create(
                                    AwsBasicCredentials.create(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                            ))
                            .region(Region.US_EAST_1) // MinIO可以使用任意region
                            .forcePathStyle(true); // 强制使用路径风格URL: endpoint/bucket/key，而不是bucket.endpoint/key

                    s3Client = builder.build();

                    logger.info("AWS S3客户端初始化成功: endpoint=" + endpoint + ", forcePathStyle=true, scheme=" + endpointUri.getScheme());
                }
            }
        }
        return s3Client;
    }

    /**
     * 获取AWS S3预签名器（用于MinIO）
     */
    private S3Presigner getS3Presigner() {
        if (s3Presigner == null) {
            synchronized (this) {
                if (s3Presigner == null) {
                    StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
                    if (minioConfig == null) {
                        throw new RuntimeException("MinIO配置为空");
                    }

                    String endpoint = minioConfig.getEndpoint();
                    // 确保endpoint不以/结尾
                    if (endpoint.endsWith("/")) {
                        endpoint = endpoint.substring(0, endpoint.length() - 1);
                    }

                    // 解析endpoint URI
                    URI endpointUri = URI.create(endpoint);
                    logger.info("初始化AWS S3预签名器: endpoint=" + endpoint + ", scheme=" + endpointUri.getScheme() +
                            ", host=" + endpointUri.getHost() + ", port=" + endpointUri.getPort());

                    // 创建S3配置，启用路径样式访问
                    S3Configuration s3Config = S3Configuration.builder()
                            .pathStyleAccessEnabled(true)  // 启用路径风格URL
                            .build();

                    // 构建S3Presigner
                    S3Presigner.Builder presignerBuilder = S3Presigner.builder()
                            .endpointOverride(endpointUri)
                            .serviceConfiguration(s3Config)  // 添加S3配置
                            .credentialsProvider(StaticCredentialsProvider.create(
                                    AwsBasicCredentials.create(minioConfig.getAccessKey(), minioConfig.getSecretKey())
                            ))
                            .region(Region.US_EAST_1); // MinIO可以使用任意region

                    s3Presigner = presignerBuilder.build();

                    logger.info("AWS S3预签名器初始化成功: endpoint=" + endpoint + ", pathStyleAccessEnabled=true, scheme=" + endpointUri.getScheme());
                }
            }
        }
        return s3Presigner;
    }

    /**
     * 完成MinIO Multipart Upload（使用AWS SDK）
     */
    private boolean completeMinioMultipartUpload(MultipartUploadTask task, List<com.airp.model.dto.request.upload.MultipartPart> parts) {
        try {
            StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
            if (minioConfig == null) {
                logger.severe("MinIO配置为空");
                return false;
            }

            S3Client client = getS3Client();
            String bucketName = minioConfig.getBucketName();
            String normalizedPath = normalizePath(task.getStoragePath(), false);
            String uploadId = task.getMinioUploadId();

            // 转换parts为AWS SDK的CompletedPart列表，按partNumber排序
            List<CompletedPart> completedParts = parts.stream()
                    .sorted(Comparator.comparing(com.airp.model.dto.request.upload.MultipartPart::getPartNumber))
                    .map(part -> CompletedPart.builder()
                            .partNumber(part.getPartNumber())
                            .eTag(part.getEtag())
                            .build())
                    .collect(Collectors.toList());

            // 使用AWS SDK完成Multipart Upload
            CompleteMultipartUploadRequest completeRequest = CompleteMultipartUploadRequest.builder()
                    .bucket(bucketName)
                    .key(normalizedPath)
                    .uploadId(uploadId)
                    .multipartUpload(CompletedMultipartUpload.builder()
                            .parts(completedParts)
                            .build())
                    .build();

            CompleteMultipartUploadResponse response = client.completeMultipartUpload(completeRequest);

            logger.info("使用AWS SDK完成MinIO Multipart Upload成功: objectName=" + normalizedPath + 
                    ", uploadId=" + uploadId + ", parts=" + parts.size() + ", etag=" + response.eTag());
            return true;

        } catch (Exception e) {
            logger.severe("使用AWS SDK完成MinIO Multipart Upload失败: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 清理过期的未完成 Multipart Upload
     * 
     * @param expireDays 过期天数（超过此天数的未完成上传将被清理）
     * @return 清理的数量
     */
    public int cleanupIncompleteMultipartUploads(int expireDays) {
        try {
            String storageType = storageFactory.getCurrentStorageType();
            if (!"minio".equalsIgnoreCase(storageType)) {
                logger.info("当前存储类型不是MinIO，跳过清理未完成上传: " + storageType);
                return 0;
            }

            StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
            if (minioConfig == null) {
                logger.severe("MinIO配置为空");
                return 0;
            }

            S3Client client = getS3Client();
            String bucketName = minioConfig.getBucketName();
            
            // 计算过期时间（毫秒）
            long expireTimeMillis = System.currentTimeMillis() - (expireDays * 24L * 60 * 60 * 1000);
            Instant expireTime = Instant.ofEpochMilli(expireTimeMillis);
            
            logger.info("开始清理MinIO中超过" + expireDays + "天的未完成Multipart Upload");

            // 查询所有未完成的 Multipart Upload
            ListMultipartUploadsRequest listRequest = ListMultipartUploadsRequest.builder()
                    .bucket(bucketName)
                    .build();

            ListMultipartUploadsResponse listResponse = client.listMultipartUploads(listRequest);
            List<MultipartUpload> uploads = listResponse.uploads();

            if (uploads == null || uploads.isEmpty()) {
                logger.info("没有未完成的Multipart Upload需要清理");
                return 0;
            }

            logger.info("查询到未完成的Multipart Upload数量: " + uploads.size());

            int cleanedCount = 0;
            int skippedCount = 0;

            for (MultipartUpload upload : uploads) {
                try {
                    // 检查是否过期
                    Instant initiatedTime = upload.initiated();
                    if (initiatedTime != null && initiatedTime.isAfter(expireTime)) {
                        // 未过期，跳过
                        skippedCount++;
                        continue;
                    }

                    // 取消过期的未完成上传
                    String uploadId = upload.uploadId();
                    String key = upload.key();

                    AbortMultipartUploadRequest abortRequest = AbortMultipartUploadRequest.builder()
                            .bucket(bucketName)
                            .key(key)
                            .uploadId(uploadId)
                            .build();

                    client.abortMultipartUpload(abortRequest);
                    cleanedCount++;

                    logger.info("已清理过期的未完成Multipart Upload: key=" + key + 
                            ", uploadId=" + uploadId + ", initiatedTime=" + initiatedTime);

                } catch (Exception e) {
                    logger.warning("清理未完成Multipart Upload失败: key=" + upload.key() + 
                            ", uploadId=" + upload.uploadId() + ", error=" + e.getMessage());
                }
            }

            logger.info("MinIO未完成Multipart Upload清理完成: 清理=" + cleanedCount + 
                    ", 跳过=" + skippedCount + ", 总数=" + uploads.size());

            return cleanedCount;

        } catch (Exception e) {
            logger.severe("清理MinIO未完成Multipart Upload失败: " + e.getMessage());
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 生成分片预签名URL（兼容旧方式）
     */
    private String generateChunkPresignedUrl(String chunkPath, String contentType) {
        String storageType = storageFactory.getCurrentStorageType();

        if ("minio".equalsIgnoreCase(storageType)) {
            if (storageFactory.getStorageService() instanceof MinioStorageService) {
                MinioStorageService minio = (MinioStorageService) storageFactory.getStorageService();
                return minio.generateUploadPresignedUrl(chunkPath, contentType, resolveMinioExpirySeconds());
            }
        } else if ("obs".equalsIgnoreCase(storageType)) {
            if (storageFactory.getStorageService() instanceof HuaweiObsStorageService) {
                HuaweiObsStorageService obs = (HuaweiObsStorageService) storageFactory.getStorageService();
                return obs.generateUploadPresignedUrl(chunkPath, contentType, resolveObsExpirySeconds());
            }
        }

        logger.warning("当前存储类型不支持分片预签名URL生成");
        return null;
    }

    /**
     * 构建存储路径（根据业务类型和文件夹信息）
     * 使用storageId（包含时间戳和扩展名）构建路径
     */
    private String buildStoragePath(DirectOssMultipartInitRequest request, String storageId, 
                                   IFileStorageService storage) {
        String businessType = request.getBusinessType();
        
        if ("resource".equalsIgnoreCase(businessType) && request.getBusinessId() != null) {
            // 资源类型：使用文件夹的存储路径 + storageId（与DirectOssUploadService保持一致）
            try {
                // 获取文件夹信息
                AirpResourceFolder folder = null;
                Long folderId = request.getFolderId();
                Long businessId = request.getBusinessId();
                
                // 处理文件夹ID：如果为null或0，则查找根目录的folder_id
                Long actualFolderId = resolveTargetFolderId(folderId, businessId);
                
                if (resourceFolderMapper != null && actualFolderId != null) {
                    folder = resourceFolderMapper.selectById(actualFolderId);
                }
                
                if (folder != null && folder.getStoragePath() != null) {
                    // 使用文件夹的存储路径 + storageId（与DirectOssUploadService保持一致）
                    String parentStoragePath = folder.getStoragePath();
                    // 使用PATH_SEPARATOR连接，而不是简单的"/"
                    String PATH_SEPARATOR = "/";
                    String finalStoragePath = parentStoragePath + PATH_SEPARATOR + storageId;
                    logger.info("构建资源存储路径 - parentStoragePath=" + parentStoragePath + 
                            ", storageId=" + storageId + ", finalStoragePath=" + finalStoragePath);
                    return finalStoragePath;
                }
            } catch (Exception e) {
                logger.warning("获取文件夹存储路径失败，使用默认路径: " + e.getMessage());
            }
        }
        
        // course类型：使用与CommonFileUploadService.uploadCourseVideo相同的路径格式
        // 格式：course/{userId}/{storageId}（与原来的逻辑保持一致）
        if ("course".equalsIgnoreCase(businessType)) {
            try {
                // 获取当前用户ID（与CommonFileUploadService.uploadCourseVideo保持一致）
                Long userId = com.airp.common.utils.SecurityUtils.getUserId();
                
                // 构建路径：course/{userId}/{storageId}
                String relativePath = "course/" + userId + "/" + storageId;
                
                // 根据存储类型决定是否添加 rootName 前缀（与CommonFileUploadService.buildStoragePath保持一致）
                StorageConfig.CommonConfig commonConfig = storageConfig.getCommon();
                String storageType = commonConfig.getType();
                
                if ("oss".equalsIgnoreCase(storageType)) {
                    String rootName = commonConfig.getRootName();
                    if (rootName != null && !rootName.isEmpty()) {
                        rootName = rootName.trim();
                        if (rootName.startsWith("/")) {
                            rootName = rootName.substring(1);
                        }
                        if (rootName.endsWith("/")) {
                            rootName = rootName.substring(0, rootName.length() - 1);
                        }
                        String finalPath = rootName + "/" + relativePath;
                        logger.info("构建课程视频存储路径 - userId=" + userId + ", storageId=" + storageId + ", finalPath=" + finalPath);
                        return finalPath;
                    }
                }
                
                // 本地存储直接返回相对路径
                logger.info("构建课程视频存储路径 - userId=" + userId + ", storageId=" + storageId + ", relativePath=" + relativePath);
                return relativePath;
            } catch (Exception e) {
                logger.warning("构建课程视频存储路径失败，使用默认路径: " + e.getMessage());
            }
        }
        
        // attachment类型：使用与ResumableUploadService.buildStoragePath相同的路径格式
        // 格式：attachment/{userId}/{storageId}（与原来的逻辑保持一致）
        if ("attachment".equalsIgnoreCase(businessType)) {
            try {
                // 获取当前用户ID（与ResumableUploadService.buildStoragePath保持一致）
                Long userId = com.airp.common.utils.SecurityUtils.getUserId();
                
                // 构建路径：attachment/{userId}/{storageId}
                String relativePath = "attachment/" + userId + "/" + storageId;
                
                // 根据存储类型决定是否添加 rootName 前缀（与CommonFileUploadService.buildStoragePath保持一致）
                StorageConfig.CommonConfig commonConfig = storageConfig.getCommon();
                String storageType = commonConfig.getType();
                
                if ("oss".equalsIgnoreCase(storageType)) {
                    String rootName = commonConfig.getRootName();
                    if (rootName != null && !rootName.isEmpty()) {
                        rootName = rootName.trim();
                        if (rootName.startsWith("/")) {
                            rootName = rootName.substring(1);
                        }
                        if (rootName.endsWith("/")) {
                            rootName = rootName.substring(0, rootName.length() - 1);
                        }
                        String finalPath = rootName + "/" + relativePath;
                        logger.info("构建附件存储路径 - userId=" + userId + ", storageId=" + storageId + ", finalPath=" + finalPath);
                        return finalPath;
                    }
                }
                
                // 本地存储直接返回相对路径
                logger.info("构建附件存储路径 - userId=" + userId + ", storageId=" + storageId + ", relativePath=" + relativePath);
                return relativePath;
            } catch (Exception e) {
                logger.warning("构建附件存储路径失败，使用默认路径: " + e.getMessage());
            }
        }
        
        // 其他情况：使用默认的资源库类型前缀
        // 注意：对于非resource/course/attachment类型，使用storageId构建路径
        String resourceLibraryType = buildResourceLibraryType(businessType);
        // 提取baseStorageId（不含扩展名）
        String baseStorageId = storageId;
        String fileExtension = getFileExtension(request.getFileName());
        if (fileExtension != null && !fileExtension.isEmpty() && storageId.endsWith(fileExtension)) {
            baseStorageId = storageId.substring(0, storageId.length() - fileExtension.length());
        }
        // 使用storageId作为文件名（包含时间戳和扩展名）
        return storage.generateStoragePath(baseStorageId, storageId, resourceLibraryType);
    }
    
    /**
     * 解析目标文件夹ID（与DirectOssUploadService保持一致）
     * 如果传入的文件夹ID为null或0，则查找资源库的根目录
     */
    private Long resolveTargetFolderId(Long folderId, Long resourceLibraryId) {
        if (folderId == null || folderId == 0) {
            if (resourceLibraryId == null) {
                throw new IllegalArgumentException("资源库ID不能为空");
            }
            Long rootFolderId = findRootFolderId(resourceLibraryId);
            if (rootFolderId == null) {
                throw new IllegalArgumentException("未找到资源库根目录：" + resourceLibraryId);
            }
            return rootFolderId;
        }
        return folderId;
    }
    
    /**
     * 查找资源库根目录ID
     */
    private Long findRootFolderId(Long resourceLibraryId) {
        if (resourceFolderMapper != null) {
            List<AirpResourceFolder> rootFolders = resourceFolderMapper.selectRootFolderByLibraryId(resourceLibraryId);
            if (rootFolders != null && !rootFolders.isEmpty()) {
                return rootFolders.get(0).getFolderId();
            }
        }
        return null;
    }
    
    /**
     * 获取文件扩展名（包含点号，与DirectOssUploadService保持一致）
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));  // 包含点号的扩展名
    }

    /**
     * 构建资源库类型前缀
     */
    private String buildResourceLibraryType(String businessType) {
        if ("resource".equalsIgnoreCase(businessType)) {
            return "resource";
        } else if ("attachment".equalsIgnoreCase(businessType)) {
            return "attachment";
        } else if ("course".equalsIgnoreCase(businessType)) {
            return "course";
        } else {
            StorageConfig.CommonConfig common = storageConfig.getCommon();
            String rootName = common != null ? common.getRootName() : "common";
            return StringUtils.isBlank(rootName) ? "common" : rootName.trim();
        }
    }

    private int resolveMinioExpirySeconds() {
        StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
        if (minioConfig == null || minioConfig.getUrlExpirationSeconds() == null) {
            return 3600; // 默认1小时
        }
        return minioConfig.getUrlExpirationSeconds();
    }

    private long resolveObsExpirySeconds() {
        StorageConfig.ObsConfig obsConfig = storageConfig.getObs();
        if (obsConfig == null || obsConfig.getUrlExpirationSeconds() == null) {
            return 3600L; // 默认1小时
        }
        return obsConfig.getUrlExpirationSeconds();
    }

    private long resolveExpirySeconds() {
        String storageType = storageFactory.getCurrentStorageType();
        if ("minio".equalsIgnoreCase(storageType)) {
            return resolveMinioExpirySeconds();
        } else if ("obs".equalsIgnoreCase(storageType)) {
            return resolveObsExpirySeconds();
        } else {
            return 3600L; // 默认1小时
        }
    }

    /**
     * 分片上传任务信息
     */
    private static class MultipartUploadTask {
        private String taskId; // 内部任务ID
        private String minioUploadId; // MinIO的uploadId（用于Multipart Upload API）
        private String storagePath;
        private String storageId;
        private String fileName;
        private Long fileSize;
        private String contentType;
        private Integer totalChunks;
        private Long chunkSize;
        private String businessType;
        private Long businessId;
        private Long folderId;
        private Long createdAt;
        private Map<Integer, String> chunkPaths; // chunkIndex -> chunkPath
        private Map<Integer, String> partEtags; // partNumber -> etag（前端上传后回调记录）

        // Getters and Setters
        public String getTaskId() { return taskId; }
        public void setTaskId(String taskId) { this.taskId = taskId; }
        public String getMinioUploadId() { return minioUploadId; }
        public void setMinioUploadId(String minioUploadId) { this.minioUploadId = minioUploadId; }
        public String getStoragePath() { return storagePath; }
        public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
        public String getStorageId() { return storageId; }
        public void setStorageId(String storageId) { this.storageId = storageId; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public Long getFileSize() { return fileSize; }
        public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
        public String getContentType() { return contentType; }
        public void setContentType(String contentType) { this.contentType = contentType; }
        public Integer getTotalChunks() { return totalChunks; }
        public void setTotalChunks(Integer totalChunks) { this.totalChunks = totalChunks; }
        public Long getChunkSize() { return chunkSize; }
        public void setChunkSize(Long chunkSize) { this.chunkSize = chunkSize; }
        public String getBusinessType() { return businessType; }
        public void setBusinessType(String businessType) { this.businessType = businessType; }
        public Long getBusinessId() { return businessId; }
        public void setBusinessId(Long businessId) { this.businessId = businessId; }
        public Long getFolderId() { return folderId; }
        public void setFolderId(Long folderId) { this.folderId = folderId; }
        public Long getCreatedAt() { return createdAt; }
        public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }
        public Map<Integer, String> getChunkPaths() { return chunkPaths; }
        public void setChunkPaths(Map<Integer, String> chunkPaths) { this.chunkPaths = chunkPaths; }
        public Map<Integer, String> getPartEtags() { return partEtags; }
        public void setPartEtags(Map<Integer, String> partEtags) { this.partEtags = partEtags; }
    }
}

