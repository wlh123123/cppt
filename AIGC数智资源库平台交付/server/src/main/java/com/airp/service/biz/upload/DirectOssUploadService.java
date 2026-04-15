package com.airp.service.biz.upload;

import com.airp.config.StorageConfig;
import com.airp.mapper.AirpResourceFolderMapper;
import com.airp.model.dto.request.upload.DirectOssUploadConfirmRequest;
import com.airp.model.dto.request.upload.DirectOssUploadInitRequest;
import com.airp.model.dto.response.upload.DirectOssUploadConfirmResponse;
import com.airp.model.dto.response.upload.DirectOssUploadInitResponse;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.HuaweiObsStorageService;
import com.airp.service.biz.storage.IFileStorageService;
import com.airp.service.biz.storage.MinioStorageService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * DirectOssUploadService
 *
 * <p>为前端提供直传 OSS 的预签名 URL 能力，同时负责规范化对象路径与文件命名规则。</p>
 *
 * <p>当前实现仅支持单次直传（simple 模式），但在接口层面预留了分片直传的扩展入口。</p>
 */
@Service
public class DirectOssUploadService {

    private static final Logger logger = Logger.getLogger(DirectOssUploadService.class.getName());

    /**
     * 默认上传模式：单次直传
     */
    private static final String UPLOAD_MODE_SIMPLE = "simple";

    @Autowired
    private FileStorageServiceFactory storageFactory;

    @Autowired
    private StorageConfig storageConfig;

    @Autowired
    private DirectResourceUploadService directResourceUploadService;

    @Autowired
    private DirectAttachmentUploadService directAttachmentUploadService;

    @Autowired
    private DirectCourseUploadService directCourseUploadService;

    @Autowired
    private AirpResourceFolderMapper airpResourceFolderMapper;

    /**
     * 路径分隔符
     */
    private static final String PATH_SEPARATOR = "/";

    /**
     * 初始化前端直传 OSS 的上传信息，返回预签名 URL 及对象路径等信息
     *
     * @param request 初始化请求
     * @return 初始化响应
     */
    public DirectOssUploadInitResponse initDirectUpload(DirectOssUploadInitRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        if (request.getFileSize() == null || request.getFileSize() <= 0) {
            throw new IllegalArgumentException("文件大小必须大于0");
        }

        String originalFileName = StringUtils.defaultIfBlank(request.getFileName(), "file");
        String contentType = StringUtils.defaultIfBlank(request.getContentType(), "application/octet-stream");
        String businessType = request.getBusinessType();

        // 获取存储服务
        IFileStorageService storage = storageFactory.getStorageService();

        // 获取文件扩展名（包含点号）
        String fileExtension = getFileExtension(originalFileName);

        // 生成存储ID：文件名_时间戳格式（与uploadFile保持一致）
        String baseStorageId = storage.generateStorageId(originalFileName);
        // 存储ID包含扩展名，与uploadFile保持一致
        String storageId = baseStorageId + fileExtension;

        logger.info("直传OSS初始化 - 文件名处理: originalFileName=" + originalFileName + 
                ", baseStorageId=" + baseStorageId + 
                ", fileExtension=" + fileExtension + 
                ", storageId=" + storageId);
        
        // 验证 storageId 格式是否正确（应该包含下划线和时间戳）
        if (!storageId.contains("_") || !storageId.endsWith(fileExtension)) {
            logger.warning("警告：storageId格式可能不正确: storageId=" + storageId + ", 期望格式: 文件名_时间戳.扩展名");
        } else {
            // 检查是否包含时间戳（14位数字）
            String withoutExt = storageId.substring(0, storageId.length() - fileExtension.length());
            if (withoutExt.length() < 15 || !withoutExt.matches(".*_\\d{14}$")) {
                logger.warning("警告：storageId可能缺少时间戳: storageId=" + storageId);
            }
        }

        // 生成存储路径：根据业务类型采用不同的路径构建方式
        String storagePath;
        if ("resource".equalsIgnoreCase(businessType)) {
            // 资源类型：使用与uploadFile相同的逻辑，基于父文件夹的storage_path
            storagePath = buildResourceStoragePath(request, storageId);
        } else if ("course".equalsIgnoreCase(businessType)) {
            // course类型：使用与CommonFileUploadService.uploadCourseVideo相同的路径格式
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            String relativePath = "course/" + userId + "/" + storageId;
            storagePath = buildStoragePathWithRootName(relativePath);
        } else if ("attachment".equalsIgnoreCase(businessType)) {
            // attachment类型：使用与ResumableUploadService.buildStoragePath相同的路径格式
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            String relativePath = "attachment/" + userId + "/" + storageId;
            storagePath = buildStoragePathWithRootName(relativePath);
        } else {
            // 其他业务类型：使用原有的generateStoragePath方式（保持兼容）
            // 注意：使用storageId作为文件名（包含时间戳和扩展名）
        String resourceLibraryType = buildResourceLibraryType(request, businessType);
            storagePath = storage.generateStoragePath(baseStorageId, storageId, resourceLibraryType);
        }

        // 生成预签名URL（仅支持对象存储类型：MinIO / OBS）
        // 注意：预签名URL中的路径就是storagePath，最后一部分是storageId（文件名_时间戳.扩展名）
        logger.info("生成预签名URL - storagePath=" + storagePath + ", storageId=" + storageId + ", 路径最后部分应该是storageId");
        String uploadUrl = generateUploadPresignedUrl(storagePath, contentType);

        if (uploadUrl == null) {
            logger.severe("生成上传预签名URL失败，storagePath=" + storagePath);
            throw new RuntimeException("生成上传预签名URL失败");
        }

        // 计算过期时间：使用各自存储配置中的 urlExpirationSeconds
        long expirySeconds = resolveExpirySeconds();
        long expireAt = Instant.now().getEpochSecond() + expirySeconds;

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", contentType);

        String uploadId = UUID.randomUUID().toString();

        DirectOssUploadInitResponse response = new DirectOssUploadInitResponse();
        response.setUploadMode(UPLOAD_MODE_SIMPLE);
        response.setUploadUrl(uploadUrl);
        response.setHttpMethod("PUT");
        response.setHeaders(Collections.unmodifiableMap(headers));
        response.setStoragePath(storagePath);
        response.setStorageId(storageId);
        response.setFileName(originalFileName);
        response.setFileSize(request.getFileSize());
        response.setExpireTime(expireAt);
        response.setUploadId(uploadId);

        logger.info("直传OSS初始化成功: businessType=" + businessType +
                ", storagePath=" + storagePath +
                ", storageId=" + storageId +
                ", fileName=" + originalFileName +
                ", uploadMode=" + response.getUploadMode());

        return response;
    }

    /**
     * 根据当前存储类型生成上传预签名URL
     *
     * @param storagePath 对象存储路径
     * @param contentType MIME 类型
     * @return 预签名URL
     */
    private String generateUploadPresignedUrl(String storagePath, String contentType) {
        // 当前资源库对象存储类型
        String storageType = storageFactory.getCurrentStorageType();

        if ("minio".equalsIgnoreCase(storageType)) {
            if (storageFactory.getStorageService() instanceof MinioStorageService) {
                MinioStorageService minio = (MinioStorageService) storageFactory.getStorageService();
                return minio.generateUploadPresignedUrl(storagePath, contentType, resolveMinioExpirySeconds());
            }
        } else if ("obs".equalsIgnoreCase(storageType)) {
            if (storageFactory.getStorageService() instanceof HuaweiObsStorageService) {
                HuaweiObsStorageService obs = (HuaweiObsStorageService) storageFactory.getStorageService();
                return obs.generateUploadPresignedUrl(storagePath, contentType, resolveObsExpirySeconds());
            }
        }

        logger.warning("当前存储类型不支持直传预签名URL生成或实例类型不匹配: type=" + storageType);
        return null;
    }

    /**
     * 构建存储路径（根据存储类型决定是否添加 rootName 前缀）
     * 与CommonFileUploadService.buildStoragePath保持一致
     * 
     * @param relativePath 相对路径（如：course/{userId}/{storageId}）
     * @return 完整存储路径
     */
    private String buildStoragePathWithRootName(String relativePath) {
        StorageConfig.CommonConfig commonConfig = storageConfig.getCommon();
        String storageType = commonConfig.getType();
        
        // 如果是对象存储（oss），需要加上 rootName 前缀
        if ("oss".equalsIgnoreCase(storageType)) {
            String rootName = commonConfig.getRootName();
            if (rootName != null && !rootName.isEmpty()) {
                // 确保 rootName 不以 / 开头或结尾
                rootName = rootName.trim();
                if (rootName.startsWith("/")) {
                    rootName = rootName.substring(1);
                }
                if (rootName.endsWith("/")) {
                    rootName = rootName.substring(0, rootName.length() - 1);
                }
                
                // 返回：rootName/relativePath
                return rootName + "/" + relativePath;
            }
        }
        
        // 本地存储直接返回相对路径
        return relativePath;
    }

    /**
     * 构建资源类型的存储路径（与uploadFile保持一致）
     * 
     * @param request 初始化请求
     * @param storageId 存储ID（包含扩展名）
     * @return 存储路径
     */
    private String buildResourceStoragePath(DirectOssUploadInitRequest request, String storageId) {
        Long folderId = request.getFolderId();
        Long businessId = request.getBusinessId();

        // 处理文件夹ID：如果为null或0，则查找根目录的folder_id
        Long actualFolderId = resolveTargetFolderId(folderId, businessId);
        logger.info("构建资源存储路径 - folderId=" + folderId + ", businessId=" + businessId + ", actualFolderId=" + actualFolderId);

        // 获取父文件夹信息
        String parentStoragePath = getParentFolderStoragePath(actualFolderId);
        logger.info("获取父文件夹存储路径 - actualFolderId=" + actualFolderId + ", parentStoragePath=" + parentStoragePath);

        // 生成存储路径：基于父文件夹的storage_path + storageId（与uploadFile保持一致）
        String finalStoragePath = buildStoragePath(parentStoragePath, storageId);
        logger.info("构建最终存储路径 - parentStoragePath=" + parentStoragePath + ", storageId=" + storageId + ", finalStoragePath=" + finalStoragePath);
        return finalStoragePath;
    }

    /**
     * 解析目标文件夹ID（与uploadFile保持一致）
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
        List<AirpResourceFolder> rootFolders = airpResourceFolderMapper.selectRootFolderByLibraryId(resourceLibraryId);
        if (rootFolders != null && !rootFolders.isEmpty()) {
            return rootFolders.get(0).getFolderId();
        }
        return null;
    }

    /**
     * 获取父文件夹的存储路径
     */
    private String getParentFolderStoragePath(Long folderId) {
        if (folderId != null) {
            AirpResourceFolder folder = airpResourceFolderMapper.selectAirpResourceFolderByFolderId(folderId);
            if (folder != null && folder.getStoragePath() != null) {
                return folder.getStoragePath();
            }
        }
        return null;
    }

    /**
     * 构建存储路径（与uploadFile保持一致）
     * 
     * @param parentStoragePath 父级存储路径
     * @param storageId 存储ID
     * @return 完整的存储路径
     */
    private String buildStoragePath(String parentStoragePath, String storageId) {
        String result;
        if (parentStoragePath != null) {
            result = parentStoragePath + PATH_SEPARATOR + storageId;
        } else {
            result = PATH_SEPARATOR + storageId;
        }
        logger.info("buildStoragePath - parentStoragePath=" + parentStoragePath + ", storageId=" + storageId + ", result=" + result);
        return result;
    }

    /**
     * 获取文件扩展名（包含点号，与uploadFile保持一致）
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));  // 包含点号的扩展名
    }

    /**
     * 根据业务类型与请求参数构建资源库类型 / 根目录前缀
     */
    private String buildResourceLibraryType(DirectOssUploadInitRequest request, String businessType) {
        // 优先使用请求中显式传入的 resourceLibraryType
        if (StringUtils.isNotBlank(request.getResourceLibraryType())) {
            return request.getResourceLibraryType().trim();
        }

        // 针对不同业务类型给出合理的默认前缀，保持与现有“上传到OSS”的目录规则一致方向
        if ("resource".equalsIgnoreCase(businessType)) {
            return "resource";
        } else if ("attachment".equalsIgnoreCase(businessType)) {
            return "attachment";
        } else if ("course".equalsIgnoreCase(businessType)) {
            return "course";
        } else {
            // 通用文件，落到 common 根目录下
            StorageConfig.CommonConfig common = storageConfig.getCommon();
            String rootName = common != null ? common.getRootName() : "common";
            if (StringUtils.isBlank(rootName)) {
                rootName = "common";
            }
            return rootName.trim();
        }
    }

    /**
     * 前端直传完成后，写入对应业务表
     */
    public DirectOssUploadConfirmResponse confirmDirectUpload(DirectOssUploadConfirmRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("请求参数不能为空");
        }
        if (StringUtils.isBlank(request.getStoragePath())) {
            throw new IllegalArgumentException("存储路径不能为空");
        }
        if (StringUtils.isBlank(request.getStorageId())) {
            throw new IllegalArgumentException("storageId不能为空");
        }
        if (request.getFileSize() == null || request.getFileSize() <= 0) {
            throw new IllegalArgumentException("文件大小必须大于0");
        }
        String bizType = request.getBusinessType().toLowerCase();
        switch (bizType) {
            case "resource":
                return directResourceUploadService.handleResourceConfirm(request);
            case "attachment":
                return directAttachmentUploadService.handleAttachmentConfirm(request);
            case "course":
                return directCourseUploadService.handleCourseConfirm(request);
            default:
                return buildSimpleResponse(request);
        }
    }

    private DirectOssUploadConfirmResponse buildSimpleResponse(DirectOssUploadConfirmRequest request) {
        IFileStorageService storage = storageFactory.getStorageService();
        String fileUrl = storage.getFileUrl(request.getStoragePath());
        DirectOssUploadConfirmResponse response = new DirectOssUploadConfirmResponse();
        response.setBusinessType(request.getBusinessType());
        response.setRecordId(null);
        response.setFileUrl(fileUrl);
        response.setStoragePath(request.getStoragePath());
        response.setStorageId(request.getStorageId());
        response.setMessage("业务类型未定义，仅返回文件URL");
        return response;
    }

    private int resolveMinioExpirySeconds() {
        StorageConfig.MinioConfig minioConfig = storageConfig.getMinio();
        if (minioConfig == null || minioConfig.getUrlExpirationSeconds() == null) {
            // 默认7天（MinIO限制的最大值）
            return 604800;
        }
        return minioConfig.getUrlExpirationSeconds();
    }

    private long resolveObsExpirySeconds() {
        StorageConfig.ObsConfig obsConfig = storageConfig.getObs();
        if (obsConfig == null || obsConfig.getUrlExpirationSeconds() == null) {
            // 默认7天
            return 604800L;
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
            // 兜底：7天
            return 604800L;
        }
    }
}


