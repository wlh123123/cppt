package com.airp.service.biz.upload;

import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.direct.DirectCourseUploadMapper;
import com.airp.model.dto.request.upload.DirectOssUploadConfirmRequest;
import com.airp.model.dto.response.upload.DirectOssUploadConfirmResponse;
import com.airp.service.biz.storage.FileStorageServiceFactory;
import com.airp.service.biz.storage.IFileStorageService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 处理课程相关文件（封面/宣传视频）的直传更新
 */
@Service
public class DirectCourseUploadService {

    private static final Logger log = LoggerFactory.getLogger(DirectCourseUploadService.class);

    @Autowired
    private DirectCourseUploadMapper directCourseUploadMapper;

    @Autowired
    private FileStorageServiceFactory storageFactory;

    public DirectOssUploadConfirmResponse handleCourseConfirm(DirectOssUploadConfirmRequest request) {
        if (request.getBusinessId() == null) {
            throw new IllegalArgumentException("课程ID不能为空");
        }

        String targetField = normalizeCourseField(request.getCourseField());
        IFileStorageService storage = storageFactory.getStorageService();
        String fileUrl = storage.getFileUrl(request.getStoragePath());
        if (StringUtils.isBlank(fileUrl)) {
            throw new IllegalStateException("无法生成课程媒资访问URL");
        }

        Date now = new Date();
        Long userId = SecurityUtils.getUserId();
        String username = SecurityUtils.getUsername();
        String operator = userId != null ? String.valueOf(userId) : "system";

        int rows;
        if ("video".equalsIgnoreCase(targetField)) {
            rows = directCourseUploadMapper.updatePromoVideo(request.getBusinessId(), fileUrl, operator, username, now);
        } else {
            rows = directCourseUploadMapper.updateCourseCover(request.getBusinessId(), fileUrl, operator, username, now);
        }

        if (rows <= 0) {
            throw new IllegalStateException("课程记录更新失败，courseId=" + request.getBusinessId());
        }

        DirectOssUploadConfirmResponse response = new DirectOssUploadConfirmResponse();
        response.setBusinessType(request.getBusinessType());
        response.setRecordId(request.getBusinessId());
        response.setFileUrl(fileUrl);
        response.setStoragePath(request.getStoragePath());
        response.setStorageId(request.getStorageId());
        response.setMessage("课程" + ("video".equalsIgnoreCase(targetField) ? "宣传视频" : "封面") + "更新成功");

        log.info("直传课程媒资更新成功: courseId={}, field={}, url={}",
                request.getBusinessId(), targetField, fileUrl);

        return response;
    }

    private String normalizeCourseField(String field) {
        if (StringUtils.isBlank(field)) {
            return "cover";
        }
        String lower = field.toLowerCase();
        if (lower.contains("video") || lower.contains("promo")) {
            return "video";
        }
        return "cover";
    }
}


