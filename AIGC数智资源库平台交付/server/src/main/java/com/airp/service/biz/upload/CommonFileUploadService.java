package com.airp.service.biz.upload;

import com.airp.common.utils.SecurityUtils;
import com.airp.config.StorageConfig;
import com.airp.model.dto.response.upload.FileUploadResult;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;

/**
 * CommonFileUploadService
 * 
 * <p>通用文件上传服务，用于课程封面、视频、用户头像等非资源库文件的上传</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/17
 */
@Service
public class CommonFileUploadService {
    
    private static final Logger logger = Logger.getLogger(CommonFileUploadService.class.getName());
    
    @Autowired
    private FileStorageServiceFactory storageFactory;
    
    @Autowired
    private StorageConfig storageConfig;
    
    // 允许的图片类型
    private static final Set<String> ALLOWED_IMAGE_TYPES = new HashSet<>();
    static {
        ALLOWED_IMAGE_TYPES.add("image/jpeg");
        ALLOWED_IMAGE_TYPES.add("image/jpg");
        ALLOWED_IMAGE_TYPES.add("image/png");
        ALLOWED_IMAGE_TYPES.add("image/gif");
    }
    
    // 允许的视频类型
    private static final Set<String> ALLOWED_VIDEO_TYPES = new HashSet<>();
    static {
        ALLOWED_VIDEO_TYPES.add("video/mp4");
        ALLOWED_VIDEO_TYPES.add("video/avi");
        ALLOWED_VIDEO_TYPES.add("video/mov");
        ALLOWED_VIDEO_TYPES.add("video/wmv");
        ALLOWED_VIDEO_TYPES.add("video/flv");
    }
    
    // 文件大小限制
    private static final long MAX_IMAGE_SIZE = 10 * 1024 * 1024;  // 10MB
    private static final long MAX_VIDEO_SIZE = 200 * 1024 * 1024; // 200MB
    
    /**
     * 上传课程封面
     * 
     * @param courseId 课程ID（可选，如果为null则使用随机ID）
     * @param file 文件
     * @return 上传结果
     */
    public FileUploadResult uploadCourseCover(Long courseId, MultipartFile file) throws IOException {
        // 1. 验证文件
        validateImageFile(file, MAX_IMAGE_SIZE);
        
        // 2. 获取当前用户ID
        Long userId = SecurityUtils.getUserId();
        
        // 3. 生成文件名
        String fileName = generateFileName("cover", file);
        
        // 4. 构建存储路径（会根据存储类型自动添加rootName）
        String storagePath = buildStoragePath("course/" + userId + "/" + fileName);
        
        // 5. 上传文件
        return uploadFile(storagePath, file);
    }
    
    /**
     * 上传宣传视频
     * 
     * @param courseId 课程ID（可选）
     * @param file 文件
     * @return 上传结果
     */
    public FileUploadResult uploadCourseVideo(Long courseId, MultipartFile file) throws IOException {
        // 1. 验证文件
        validateVideoFile(file, MAX_VIDEO_SIZE);
        
        // 2. 获取当前用户ID
        Long userId = SecurityUtils.getUserId();
        
        // 3. 生成文件名
        String fileName = generateFileName("video", file);
        
        // 4. 构建存储路径（会根据存储类型自动添加rootName）
        String storagePath = buildStoragePath("course/" + userId + "/" + fileName);
        
        // 5. 上传文件
        return uploadFile(storagePath, file);
    }
    
    /**
     * 构建存储路径
     * 根据存储类型决定是否添加 rootName 前缀
     * 
     * @param relativePath 相对路径（如：course/{userId}/{fileName}）
     * @return 完整存储路径
     */
    private String buildStoragePath(String relativePath) {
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
     * 删除课程封面
     * 
     * @param coverUrl 封面URL
     * @return 是否删除成功
     */
    public boolean deleteCourseCover(String coverUrl) {
        if (coverUrl == null || coverUrl.isEmpty()) {
            return false;
        }
        
        try {
            // 从URL中提取存储路径
            String storagePath = extractStoragePathFromUrl(coverUrl);
            
            // 获取存储服务并删除
            IFileStorageService storage = storageFactory.getCommonStorageService();
            boolean success = storage.deleteFile(storagePath);
            
            if (success) {
                logger.info("课程封面删除成功: " + storagePath);
            } else {
                logger.warning("课程封面删除失败: " + storagePath);
            }
            
            return success;
        } catch (Exception e) {
            logger.severe("删除课程封面异常: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 删除宣传视频
     * 
     * @param videoUrl 视频URL
     * @return 是否删除成功
     */
    public boolean deleteCourseVideo(String videoUrl) {
        if (videoUrl == null || videoUrl.isEmpty()) {
            return false;
        }
        
        try {
            String storagePath = extractStoragePathFromUrl(videoUrl);
            IFileStorageService storage = storageFactory.getCommonStorageService();
            boolean success = storage.deleteFile(storagePath);
            
            if (success) {
                logger.info("宣传视频删除成功: " + storagePath);
            } else {
                logger.warning("宣传视频删除失败: " + storagePath);
            }
            
            return success;
        } catch (Exception e) {
            logger.severe("删除宣传视频异常: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 通用文件上传方法
     * 
     * @param storagePath 存储路径
     * @param file 文件
     * @return 上传结果
     */
    private FileUploadResult uploadFile(String storagePath, MultipartFile file) throws IOException {
        logger.info("开始上传文件: " + storagePath);
        
        // 获取通用存储服务
        IFileStorageService storage = storageFactory.getCommonStorageService();
        
        // 上传文件
        boolean success = storage.uploadFile(storagePath, file.getInputStream(), file.getContentType());
        
        if (!success) {
            throw new RuntimeException("文件上传失败");
        }
        
        // 生成访问URL
        String url = storage.getFileUrl(storagePath);
        
        logger.info("文件上传成功，访问URL: " + url);
        
        // 返回结果
        return new FileUploadResult(url, file.getOriginalFilename(), file.getSize(), storagePath);
    }
    
    /**
     * 验证图片文件
     * 
     * @param file 文件
     * @param maxSize 最大大小
     */
    private void validateImageFile(MultipartFile file, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("不支持的图片格式，仅支持 JPG、PNG、GIF");
        }
        
        // 验证文件大小
        if (file.getSize() > maxSize) {
            long maxSizeMB = maxSize / 1024 / 1024;
            throw new IllegalArgumentException("图片大小不能超过 " + maxSizeMB + "MB");
        }
        
        // 验证文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
    }
    
    /**
     * 验证视频文件
     * 
     * @param file 文件
     * @param maxSize 最大大小
     */
    private void validateVideoFile(MultipartFile file, long maxSize) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_VIDEO_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("不支持的视频格式，仅支持 MP4、AVI、MOV、WMV、FLV");
        }
        
        // 验证文件大小
        if (file.getSize() > maxSize) {
            long maxSizeMB = maxSize / 1024 / 1024;
            throw new IllegalArgumentException("视频大小不能超过 " + maxSizeMB + "MB");
        }
        
        // 验证文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
    }
    
    /**
     * 生成文件名
     * 格式：{prefix}_{timestamp}.{ext}
     * 
     * @param prefix 前缀
     * @param file 文件
     * @return 文件名
     */
    private String generateFileName(String prefix, MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        
        // 生成时间戳
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        
        // 清理前缀中的特殊字符
        String cleanPrefix = sanitizeFileName(prefix);
        
        return cleanPrefix + "_" + timestamp + extension;
    }
    
    /**
     * 清理文件名中的特殊字符
     * 
     * @param fileName 文件名
     * @return 清理后的文件名
     */
    private String sanitizeFileName(String fileName) {
        if (fileName == null) {
            return "file";
        }
        // 只保留字母、数字、下划线、连字符
        return fileName.replaceAll("[^a-zA-Z0-9_-]", "_");
    }
    
    /**
     * 从URL中提取存储路径
     * 
     * @param url 完整URL
     * @return 存储路径
     */
    private String extractStoragePathFromUrl(String url) {
        // 本地存储：http://localhost:8089/files/course/{userId}/xxx.jpg -> course/{userId}/xxx.jpg
        // 对象存储：http://xxx.com/bucket/common/course/{userId}/xxx.jpg -> common/course/{userId}/xxx.jpg
        
        if (url == null || url.isEmpty()) {
            throw new IllegalArgumentException("URL不能为空");
        }
        
        // 如果是本地存储
        if (url.contains("/files/")) {
            int index = url.indexOf("/files/");
            return url.substring(index + 7); // 跳过 "/files/"，返回 course/{userId}/xxx.jpg
        }
        
        // 如果是对象存储，提取 bucket 之后的完整路径（包括 rootName）
        StorageConfig.CommonConfig commonConfig = storageConfig.getCommon();
        String bucketName = commonConfig.getBucketName();
        
        // 尝试从URL中提取 bucketName 之后的路径
        if (bucketName != null && url.contains("/" + bucketName + "/")) {
            int index = url.indexOf("/" + bucketName + "/");
            String pathAfterBucket = url.substring(index + bucketName.length() + 2); // 跳过 "/{bucketName}/"
            
            // 去掉 URL 参数（如果有）
            if (pathAfterBucket.contains("?")) {
                pathAfterBucket = pathAfterBucket.substring(0, pathAfterBucket.indexOf("?"));
            }
            
            return pathAfterBucket; // 返回 common/course/{userId}/xxx.jpg
        }
        
        // 如果是对象存储但找不到 bucketName，尝试提取 rootName 开始的路径
        String rootName = commonConfig.getRootName();
        if (rootName != null && url.contains("/" + rootName + "/")) {
            int index = url.indexOf("/" + rootName + "/");
            String pathFromRoot = url.substring(index + 1); // 保留 "{rootName}/..."
            
            // 去掉 URL 参数
            if (pathFromRoot.contains("?")) {
                pathFromRoot = pathFromRoot.substring(0, pathFromRoot.indexOf("?"));
            }
            
            return pathFromRoot; // 返回 common/course/{userId}/xxx.jpg
        }
        
        // 兜底：尝试提取最后的路径部分
        if (url.contains("/course/")) {
            int index = url.indexOf("/course/");
            String pathFromCourse = url.substring(index + 1); // 保留 "course/..."
            
            // 去掉 URL 参数
            if (pathFromCourse.contains("?")) {
                pathFromCourse = pathFromCourse.substring(0, pathFromCourse.indexOf("?"));
            }
            
            return pathFromCourse;
        }
        
        throw new IllegalArgumentException("无法从URL中提取存储路径: " + url);
    }
}

