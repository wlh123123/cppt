package com.airp.service.biz.upload;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.direct.DirectResourceFolderMapper;
import com.airp.mapper.direct.DirectResourceUploadMapper;
import com.airp.model.dto.request.upload.DirectOssUploadConfirmRequest;
import com.airp.model.dto.response.upload.DirectOssUploadConfirmResponse;
import com.airp.model.entity.resource.AirpResource;
import com.airp.model.entity.resource.AirpResourceFolder;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 处理资源类文件的直传落库逻辑
 */
@Service
public class DirectResourceUploadService {

    private static final Logger log = LoggerFactory.getLogger(DirectResourceUploadService.class);

    @Autowired
    private DirectResourceUploadMapper resourceUploadMapper;

    @Autowired
    private DirectResourceFolderMapper resourceFolderMapper;

    @Autowired
    private FileStorageServiceFactory storageFactory;

    public DirectOssUploadConfirmResponse handleResourceConfirm(DirectOssUploadConfirmRequest request) {
        if (request.getBusinessId() == null) {
            throw new IllegalArgumentException("资源库ID不能为空");
        }

        // 处理文件夹ID：如果为null，查找资源库的根目录文件夹
        Long folderId = request.getFolderId();
        AirpResourceFolder folder = null;

        if (folderId != null && folderId > 0) {
            // 指定了文件夹ID，查询该文件夹
            folder = resourceFolderMapper.selectById(folderId);
            if (folder == null) {
                throw new IllegalArgumentException("文件夹不存在: " + folderId);
            }
            if (!request.getBusinessId().equals(folder.getResourceLibraryId())) {
                throw new IllegalArgumentException("文件夹不属于指定的资源库");
            }
        } else {
            // folderId 为 null 或 0，查找资源库的根目录文件夹
            List<AirpResourceFolder> rootFolders = resourceFolderMapper.selectRootFolderByLibraryId(request.getBusinessId());
            if (rootFolders == null || rootFolders.isEmpty()) {
                throw new IllegalArgumentException("资源库根目录不存在，请先创建根目录文件夹");
            }
            folder = rootFolders.get(0);
            folderId = folder.getFolderId(); // 使用根目录的folderId
        }

        String resourceName = StringUtils.defaultIfBlank(request.getResourceName(), deriveDisplayName(request.getFileName()));
        String filePath = buildFilePath(folder.getFolderPath(), resourceName);
        String storageType = storageFactory.getCurrentStorageType();
        IFileStorageService storage = storageFactory.getStorageService();

        AirpResource entity = new AirpResource();
        entity.setResourceName(resourceName);
        entity.setOriginalFileName(request.getFileName());
        entity.setFilePath(filePath);
        entity.setFileType(extractExtension(request.getFileName()));
        entity.setFileSize(request.getFileSize());
        entity.setFolderId(folderId);
        entity.setResourceLibraryId(request.getBusinessId());
        entity.setStorageId(request.getStorageId());
        entity.setStorageType(storageType);
        entity.setStoragePath(request.getStoragePath());
        entity.setParentStorageId(folder.getStorageId());
        entity.setAuditStatus("0");
        entity.setIsFavorite("0");
        entity.setDownloadCount(0L);
        entity.setViewCount(0L);
        entity.setDelFlag("0");
        entity.setArchiveStatus("0");
        entity.setKnowledgeBaseStatus(0);

        Date now = new Date();
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        String operator = userId != null ? String.valueOf(userId) : "system";

        entity.setCreateBy(operator);
        entity.setCreateUser(username);
        entity.setCreateTime(now);
        entity.setUpdateBy(operator);
        entity.setUpdateUser(username);
        entity.setUpdateTime(now);

        int inserted = resourceUploadMapper.insert(entity);
        if (inserted <= 0) {
            throw new IllegalStateException("资源记录创建失败");
        }

        String fileUrl = storage.getFileUrl(request.getStoragePath());
        if (StringUtils.isBlank(fileUrl)) {
            throw new IllegalStateException("无法生成资源文件访问URL");
        }

        DirectOssUploadConfirmResponse response = new DirectOssUploadConfirmResponse();
        response.setBusinessType(request.getBusinessType());
        response.setRecordId(entity.getResourceId());
        response.setFileUrl(fileUrl);
        response.setStoragePath(request.getStoragePath());
        response.setStorageId(request.getStorageId());
        response.setMessage("资源文件记录创建成功");

        log.info("直传资源写入成功: resourceId={}, libraryId={}, folderId={}",
                entity.getResourceId(), request.getBusinessId(), folderId);

        return response;
    }

    private String deriveDisplayName(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return "未命名文件";
        }
        return fileName;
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

    private String buildFilePath(String folderPath, String fileName) {
        String basePath = StringUtils.defaultIfBlank(folderPath, "/");
        if (!basePath.endsWith("/")) {
            basePath = basePath + "/";
        }
        return basePath + fileName;
    }
}


