package com.airp.service.biz.upload;

import com.airp.common.utils.SecurityUtils;
import com.airp.config.StorageConfig;
import com.airp.mapper.upload.AirpAttachmentMapper;
import com.airp.model.entity.upload.AirpAttachment;
import com.airp.model.entity.upload.AirpFileUploadTask;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.Date;

/**
 * AttachmentService
 * 
 * <p>附件管理服务</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/20
 */
@Service
@Transactional
public class AttachmentService {
    
    private static final Logger log = LoggerFactory.getLogger(AttachmentService.class);
    
    @Autowired
    private AirpAttachmentMapper attachmentMapper;
    
    @Autowired
    private FileStorageServiceFactory storageServiceFactory;
    
    @Autowired
    private StorageConfig storageConfig;
    
    /**
     * 从上传任务创建附件记录（合并时立即创建，此时oss_path为空）
     * 
     * @param task 上传任务
     * @return 附件记录
     */
    public AirpAttachment createAttachmentFromTask(AirpFileUploadTask task) {
        return createAttachmentInternal(task, null, null, null);
    }

    /**
     * 从上传任务创建带OSS信息的附件记录（同步上传成功后调用）
     *
     * @param task 上传任务（需包含OSS路径信息）
     * @return 附件记录
     */
    public AirpAttachment createAttachmentWithOss(AirpFileUploadTask task) {
        if (task.getOssPath() == null || task.getOssPath().trim().isEmpty()) {
            throw new IllegalArgumentException("OSS路径为空，无法创建附件记录");
        }
        return createAttachmentInternal(task, task.getOssPath(), task.getOssBucket(), task.getOssKey());
    }

    private AirpAttachment createAttachmentInternal(AirpFileUploadTask task,
                                                    String ossPath,
                                                    String ossBucket,
                                                    String ossKey) {
        log.info("从任务创建附件记录: taskId={}, fileName={}, businessType={}, withOss={}",
                task.getTaskId(), task.getFileName(), task.getBusinessType(), ossPath != null);

        // 获取存储服务，确定存储类型
        IFileStorageService storageService = storageServiceFactory.getCommonStorageService();
        String storageType = determineStorageType(storageService);

        AirpAttachment attachment = new AirpAttachment();
        attachment.setFileName(task.getFileName());
        attachment.setFileSize(task.getFileSize());
        attachment.setFileType(task.getFileType());
        attachment.setContentType(task.getContentType());
        attachment.setFileHash(task.getFileHash());
        attachment.setStorageType(storageType);

        // 业务关联
        attachment.setBusinessType(task.getBusinessType());
        attachment.setBusinessId(task.getBusinessId());
        attachment.setUploadTaskId(task.getTaskId());

        // 状态
        attachment.setStatus("0");
        attachment.setDelFlag("0");

        // 获取当前用户信息
        try {
            String userId = String.valueOf(SecurityUtils.getUserId());
            String username = SecurityUtils.getUsername();
            attachment.setCreateBy(userId);
            attachment.setCreateUser(username);
        } catch (Exception e) {
            attachment.setCreateBy(task.getCreateBy());
            attachment.setCreateUser(task.getCreateUser());
        }

        attachment.setUpdateBy(attachment.getCreateBy());
        attachment.setUpdateUser(attachment.getCreateUser());

        Date currentTime = new Date();
        attachment.setCreateTime(currentTime);
        attachment.setUpdateTime(currentTime);

        // OSS信息
        attachment.setOssPath(ossPath);
        attachment.setOssBucket(ossBucket);
        attachment.setOssKey(ossKey);

        attachmentMapper.insert(attachment);

        log.info("附件记录创建成功: attachmentId={}, fileName={}, storageType={}, hasOss={}",
                attachment.getAttachmentId(), attachment.getFileName(), attachment.getStorageType(), ossPath != null);

        return attachment;
    }
    
    /**
     * 根据附件ID查询附件
     * 
     * @param attachmentId 附件ID
     * @return 附件记录，不存在或已删除返回null
     */
    public AirpAttachment getAttachmentById(Long attachmentId) {
        if (attachmentId == null) {
            return null;
        }
        
        AirpAttachment attachment = attachmentMapper.selectById(attachmentId);
        if (attachment == null || !"0".equals(attachment.getDelFlag())) {
            return null;
        }
        
        return attachment;
    }
    
    /**
     * 根据附件ID获取文件访问URL
     * 
     * @param attachmentId 附件ID
     * @return 文件访问URL，如果附件不存在或OSS未上传完成返回null
     */
    public String getFileAccessUrl(Long attachmentId) {
        AirpAttachment attachment = getAttachmentById(attachmentId);
        if (attachment == null) {
            log.warn("附件不存在或已删除: attachmentId={}", attachmentId);
            return null;
        }
        
        // 检查OSS路径是否已填充（如果为空，说明还在上传中）
        if (attachment.getOssPath() == null || attachment.getOssPath().trim().isEmpty()) {
            log.warn("附件OSS路径为空，文件可能还在上传中: attachmentId={}", attachmentId);
            return null;
        }
        
        // 获取存储服务
        IFileStorageService storageService = getStorageService(attachment.getStorageType());
        if (storageService == null) {
            log.error("无法获取存储服务: storageType={}, attachmentId={}", 
                    attachment.getStorageType(), attachmentId);
            return null;
        }
        
        // 生成OSS预签名URL
        String ossUrl = storageService.getFileUrl(attachment.getOssPath());
        if (ossUrl == null || ossUrl.trim().isEmpty()) {
            log.error("无法生成OSS URL: attachmentId={}, ossPath={}", 
                    attachmentId, attachment.getOssPath());
            return null;
        }
        
        // 使用 URI 规范化 URL，确保正确编码（预签名 URL 通常已编码，这里确保格式正确）
        try {
            URI uri = new URI(ossUrl);
            // 返回规范化的 URL（已正确编码）
            return uri.toASCIIString();
        } catch (java.net.URISyntaxException e) {
            log.warn("URL格式异常，尝试直接使用: attachmentId={}, url={}, error={}", 
                    attachmentId, ossUrl, e.getMessage());
            // 如果 URI 解析失败，返回原始 URL（预签名 URL 通常已编码）
            return ossUrl;
        }
    }
    
    /**
     * 更新附件的OSS路径（OSS上传完成后调用）
     * 
     * @param uploadTaskId 上传任务ID
     * @param ossPath OSS存储路径
     * @param ossBucket OSS存储桶名称
     * @param ossKey OSS对象键
     * @return 是否成功
     */
    public boolean updateAttachmentOssPath(Long uploadTaskId, String ossPath, String ossBucket, String ossKey) {
        log.info("更新附件OSS路径: uploadTaskId={}, ossPath={}", uploadTaskId, ossPath);
        
        // 根据上传任务ID查询附件
        AirpAttachment attachment = attachmentMapper.selectByUploadTaskId(uploadTaskId);
        if (attachment == null) {
            log.warn("附件不存在: uploadTaskId={}", uploadTaskId);
            return false;
        }
        
        // 更新OSS信息
        attachment.setOssPath(ossPath);
        attachment.setOssBucket(ossBucket);
        attachment.setOssKey(ossKey);
        attachment.setUpdateTime(new Date());
        
        // 获取当前用户信息
        try {
            String userId = String.valueOf(SecurityUtils.getUserId());
            String username = SecurityUtils.getUsername();
            attachment.setUpdateBy(userId);
            attachment.setUpdateUser(username);
        } catch (Exception e) {
            // 如果获取不到用户信息，使用创建者信息
            attachment.setUpdateBy(attachment.getCreateBy());
            attachment.setUpdateUser(attachment.getCreateUser());
        }
        
        int result = attachmentMapper.updateById(attachment);
        
        if (result > 0) {
            log.info("附件OSS路径更新成功: attachmentId={}, ossPath={}", 
                    attachment.getAttachmentId(), ossPath);
            return true;
        } else {
            log.error("附件OSS路径更新失败: attachmentId={}", attachment.getAttachmentId());
            return false;
        }
    }
    
    /**
     * 删除附件（逻辑删除）
     * 
     * @param attachmentId 附件ID
     * @return 是否成功
     */
    public boolean deleteAttachment(Long attachmentId) {
        log.info("删除附件: attachmentId={}", attachmentId);
        
        AirpAttachment attachment = getAttachmentById(attachmentId);
        if (attachment == null) {
            log.warn("附件不存在或已删除: attachmentId={}", attachmentId);
            return false;
        }
        
        // 逻辑删除
        attachment.setDelFlag("2");
        attachment.setUpdateTime(new Date());
        
        try {
            String userId = String.valueOf(SecurityUtils.getUserId());
            String username = SecurityUtils.getUsername();
            attachment.setUpdateBy(userId);
            attachment.setUpdateUser(username);
        } catch (Exception e) {
            attachment.setUpdateBy(attachment.getCreateBy());
            attachment.setUpdateUser(attachment.getCreateUser());
        }
        
        int result = attachmentMapper.updateById(attachment);
        
        if (result > 0) {
            log.info("附件删除成功: attachmentId={}", attachmentId);
            return true;
        } else {
            log.error("附件删除失败: attachmentId={}", attachmentId);
            return false;
        }
    }
    
    /**
     * 确定存储类型
     * 
     * @param storageService 存储服务
     * @return 存储类型（obs、minio或local）
     */
    private String determineStorageType(IFileStorageService storageService) {
        String storageType = storageService.getStorageType();
        if ("obs".equalsIgnoreCase(storageType)) {
            return "obs";
        } else if ("minio".equalsIgnoreCase(storageType)) {
            return "minio";
        } else if ("local".equalsIgnoreCase(storageType)) {
            return "local";
        } else {
            // 根据配置判断
            String configType = storageConfig.getType();
            if ("obs".equalsIgnoreCase(configType)) {
                return "obs";
            } else if ("minio".equalsIgnoreCase(configType)) {
                return "minio";
            } else {
                return "oss";
            }
        }
    }
    
    /**
     * 根据存储类型获取存储服务
     * 
     * @param storageType 存储类型（obs、minio、local）
     * @return 存储服务
     */
    private IFileStorageService getStorageService(String storageType) {
        if ("obs".equalsIgnoreCase(storageType) || "minio".equalsIgnoreCase(storageType)) {
            // OBS和MinIO都使用通用存储服务
            return storageServiceFactory.getCommonStorageService();
        } else if ("local".equalsIgnoreCase(storageType)) {
            return storageServiceFactory.getStorageService("local");
        } else {
            // 默认使用通用存储服务
            return storageServiceFactory.getCommonStorageService();
        }
    }
}

