package com.airp.service.biz.upload;

import com.airp.common.utils.SecurityUtils;
import com.airp.config.StorageConfig;
import com.airp.mapper.direct.DirectAttachmentUploadMapper;
import com.airp.model.dto.request.upload.DirectOssUploadConfirmRequest;
import com.airp.model.dto.response.upload.DirectOssUploadConfirmResponse;
import com.airp.model.entity.upload.AirpAttachment;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 处理附件类直传的落库逻辑
 */
@Service
public class DirectAttachmentUploadService {

    private static final Logger log = LoggerFactory.getLogger(DirectAttachmentUploadService.class);

    @Autowired
    private DirectAttachmentUploadMapper attachmentUploadMapper;

    @Autowired
    private FileStorageServiceFactory storageFactory;

    @Autowired
    private StorageConfig storageConfig;

    public DirectOssUploadConfirmResponse handleAttachmentConfirm(DirectOssUploadConfirmRequest request) {
        String storageType = storageFactory.getCurrentStorageType();
        String bucketName = resolveBucketName(storageType);
        if (StringUtils.isBlank(bucketName)) {
            throw new IllegalStateException("未配置对象存储桶名称");
        }

        IFileStorageService storage = storageFactory.getStorageService();

        AirpAttachment attachment = new AirpAttachment();
        attachment.setFileName(request.getFileName());
        attachment.setFileSize(request.getFileSize());
        attachment.setFileType(extractExtension(request.getFileName()));
        attachment.setContentType(request.getContentType());
        attachment.setOssPath(request.getStoragePath());
        attachment.setOssKey(request.getStoragePath());
        attachment.setOssBucket(bucketName);
        attachment.setStorageType(storageType);
        attachment.setBusinessType(StringUtils.defaultIfBlank(request.getBizCode(), request.getBusinessType()));
        attachment.setBusinessId(request.getBusinessId());
        attachment.setStatus("0");
        attachment.setDelFlag("0");

        Date now = new Date();
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        String operator = userId != null ? String.valueOf(userId) : "system";

        attachment.setCreateBy(operator);
        attachment.setCreateUser(username);
        attachment.setCreateTime(now);
        attachment.setUpdateBy(operator);
        attachment.setUpdateUser(username);
        attachment.setUpdateTime(now);

        int inserted = attachmentUploadMapper.insert(attachment);
        if (inserted <= 0) {
            throw new IllegalStateException("附件记录创建失败");
        }

        String fileUrl = storage.getFileUrl(request.getStoragePath());
        if (StringUtils.isBlank(fileUrl)) {
            throw new IllegalStateException("无法生成附件访问URL");
        }

        DirectOssUploadConfirmResponse response = new DirectOssUploadConfirmResponse();
        response.setBusinessType(request.getBusinessType());
        response.setRecordId(attachment.getAttachmentId());
        response.setFileUrl(fileUrl);
        response.setStoragePath(request.getStoragePath());
        response.setStorageId(request.getStorageId());
        response.setMessage("附件记录创建成功");

        log.info("直传附件写入成功: attachmentId={}, businessType={}, businessId={}",
                attachment.getAttachmentId(), attachment.getBusinessType(), attachment.getBusinessId());

        return response;
    }

    private String resolveBucketName(String storageType) {
        if ("minio".equalsIgnoreCase(storageType) && storageConfig.getMinio() != null) {
            return storageConfig.getMinio().getBucketName();
        }
        if ("obs".equalsIgnoreCase(storageType) && storageConfig.getObs() != null) {
            return storageConfig.getObs().getBucketName();
        }
        return null;
    }

    private String extractExtension(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return "";
        }
        int idx = fileName.lastIndexOf('.');
        if (idx >= 0 && idx < fileName.length() - 1) {
            return fileName.substring(idx + 1);
        }
        return "";
    }
}


