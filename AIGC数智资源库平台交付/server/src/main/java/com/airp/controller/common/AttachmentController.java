package com.airp.controller.common;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.entity.upload.AirpAttachment;
import com.airp.model.dto.response.upload.AttachmentPresignedUrlVO;
import com.airp.service.biz.upload.AttachmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;

import javax.validation.constraints.NotNull;

/**
 * AttachmentController
 * 
 * <p>附件管理控制器，提供附件访问接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/20
 */
@Api(tags = "附件管理")
@RestController
@RequestMapping("/api/attachment")
public class AttachmentController {
    
    private static final Logger log = LoggerFactory.getLogger(AttachmentController.class);
    
    @Autowired
    private AttachmentService attachmentService;
    
    /**
     * 文件访问接口（统一入口）
     * 
     * <p>前端使用统一地址访问文件：/file?id=attachment_id</p>
     * <p>后端根据附件ID查询附件信息，生成OSS预签名URL，并在前面加重定向前缀，直接返回重定向URL</p>
     * 
     * @param id 附件ID
     * @return 重定向的OSS地址（带重定向前缀）
     */
    @GetMapping("/file")
    @ApiOperation("获取文件访问URL（返回302重定向）")
    public ResponseEntity<Void> getFileUrl(
            @ApiParam(value = "附件ID", required = true) @RequestParam("id") @NotNull(message = "附件ID不能为空") Long id) {
        try {
            log.info("获取文件访问URL: attachmentId={}", id);
            
            // 查询附件信息
            AirpAttachment attachment = attachmentService.getAttachmentById(id);
            if (attachment == null) {
                log.warn("附件不存在或已删除: attachmentId={}", id);
                throw new RuntimeException("附件不存在或已删除");
            }
            
            // 检查OSS路径是否已填充（如果为空，说明还在上传中）
            if (attachment.getOssPath() == null || attachment.getOssPath().trim().isEmpty()) {
                log.warn("附件OSS路径为空，文件可能还在上传中: attachmentId={}", id);
                throw new RuntimeException("文件正在上传中，请稍后再试");
            }
            
            // 获取文件访问URL（Service 层已确保 URL 正确编码）
            String fileUrl = attachmentService.getFileAccessUrl(id);
            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                log.error("无法生成文件访问URL: attachmentId={}", id);
                throw new RuntimeException("无法生成文件访问URL");
            }

            log.info("获取文件访问URL成功: attachmentId={}, fileName={}, location={}", 
                    id, attachment.getFileName(), fileUrl);

            return ResponseEntity.status(HttpStatus.FOUND)
                    .location(URI.create(fileUrl))
                    .build();
            
        } catch (Exception e) {
            log.error("获取文件访问URL失败: attachmentId={}, error={}", id, e.getMessage(), e);
            throw new RuntimeException("获取文件访问URL失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取附件信息
     * 
     * @param id 附件ID
     * @return 附件信息
     */
    @GetMapping("/{id}")
    @ApiOperation("获取附件信息")
    public ApiResponse<AirpAttachment> getAttachment(
            @ApiParam(value = "附件ID", required = true) @PathVariable("id") @NotNull(message = "附件ID不能为空") Long id) {
        
        try {
            log.info("获取附件信息: attachmentId={}", id);
            
            AirpAttachment attachment = attachmentService.getAttachmentById(id);
            if (attachment == null) {
                log.warn("附件不存在或已删除: attachmentId={}", id);
                return ApiResponse.error(ResponseCode.NOT_FOUND, "附件不存在或已删除");
            }
            
            return ApiResponse.success(attachment, "获取附件信息成功");
            
        } catch (Exception e) {
            log.error("获取附件信息失败: attachmentId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取附件信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取附件OSS预签名URL
     * 
     * <p>根据附件ID获取OSS预签名URL，返回JSON格式，不进行重定向</p>
     * <p>与 /file 接口的区别：</p>
     * <ul>
     *   <li>/file：返回302重定向，直接跳转到OSS地址</li>
     *   <li>/url/{id}：返回JSON格式的ApiResponse，包含预签名URL</li>
     * </ul>
     * 
     * @param id 附件ID
     * @return 包含预签名URL的响应对象
     */
    @GetMapping("/url/{id}")
    @ApiOperation("获取附件OSS预签名URL（返回JSON，不重定向）")
    public ApiResponse<AttachmentPresignedUrlVO> getFilePresignedUrl(
            @ApiParam(value = "附件ID", required = true) @PathVariable("id") @NotNull(message = "附件ID不能为空") Long id) {
        try {
            log.info("获取附件OSS预签名URL: attachmentId={}", id);
            
            // 查询附件信息
            AirpAttachment attachment = attachmentService.getAttachmentById(id);
            if (attachment == null) {
                log.warn("附件不存在或已删除: attachmentId={}", id);
                return ApiResponse.error(ResponseCode.NOT_FOUND, "附件不存在或已删除");
            }
            
            // 检查OSS路径是否已填充（如果为空，说明还在上传中）
            if (attachment.getOssPath() == null || attachment.getOssPath().trim().isEmpty()) {
                log.warn("附件OSS路径为空，文件可能还在上传中: attachmentId={}", id);
                return ApiResponse.error(ResponseCode.BUSINESS_ERROR, "文件正在上传中，请稍后再试");
            }
            
            // 获取文件访问URL（Service 层已确保 URL 正确编码）
            String fileUrl = attachmentService.getFileAccessUrl(id);
            if (fileUrl == null || fileUrl.trim().isEmpty()) {
                log.error("无法生成文件访问URL: attachmentId={}", id);
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "无法生成文件访问URL");
            }

            // 构建返回结果
            AttachmentPresignedUrlVO result = new AttachmentPresignedUrlVO();
            result.setUrl(fileUrl);
            result.setFileName(attachment.getFileName());
            result.setFileSize(attachment.getFileSize() != null ? String.valueOf(attachment.getFileSize()) : "0");
            result.setContentType(attachment.getContentType() != null ? attachment.getContentType() : "");

            log.info("获取附件OSS预签名URL成功: attachmentId={}, fileName={}", id, attachment.getFileName());
            return ApiResponse.success(result, "获取预签名URL成功");
            
        } catch (Exception e) {
            log.error("获取附件OSS预签名URL失败: attachmentId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取预签名URL失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除附件（逻辑删除）
     * 
     * @param id 附件ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除附件")
    public ApiResponse<Void> deleteAttachment(
            @ApiParam(value = "附件ID", required = true) @PathVariable("id") @NotNull(message = "附件ID不能为空") Long id) {
        
        try {
            log.info("删除附件: attachmentId={}", id);
            
            boolean success = attachmentService.deleteAttachment(id);
            if (!success) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "附件不存在或已删除");
            }
            
            return ApiResponse.success(null, "删除附件成功");
            
        } catch (Exception e) {
            log.error("删除附件失败: attachmentId={}, error={}", id, e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除附件失败: " + e.getMessage());
        }
    }
}

