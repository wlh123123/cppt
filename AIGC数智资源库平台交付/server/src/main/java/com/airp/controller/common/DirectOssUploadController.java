package com.airp.controller.common;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.upload.DirectOssMultipartChunkUrlRequest;
import com.airp.model.dto.request.upload.DirectOssMultipartCompleteRequest;
import com.airp.model.dto.request.upload.DirectOssMultipartInitRequest;
import com.airp.model.dto.request.upload.DirectOssUploadConfirmRequest;
import com.airp.model.dto.request.upload.DirectOssUploadInitRequest;
import com.airp.model.dto.response.upload.DirectOssMultipartChunkUrlResponse;
import com.airp.model.dto.response.upload.DirectOssMultipartCompleteResponse;
import com.airp.model.dto.response.upload.DirectOssMultipartInitResponse;
import com.airp.model.dto.response.upload.DirectOssUploadConfirmResponse;
import com.airp.model.dto.response.upload.DirectOssUploadInitResponse;
import com.airp.service.biz.upload.DirectOssMultipartService;
import com.airp.service.biz.upload.DirectOssUploadService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * DirectOssUploadController
 *
 * <p>提供前端直传 OSS 的能力：返回预签名上传URL，前端拿到URL后直接把文件上传到对象存储。</p>
 *
 * <p>当前仅实现“上传”链路，下载仍沿用原有接口和逻辑。</p>
 */
@Api(tags = "OSS直传（仅上传）")
@RestController
@RequestMapping("/api/common/oss")
@Validated
public class DirectOssUploadController {

    private static final Logger log = LoggerFactory.getLogger(DirectOssUploadController.class);

    @Autowired
    private DirectOssUploadService directOssUploadService;

    @Autowired
    private DirectOssMultipartService directOssMultipartService;

    /**
     * 初始化前端直传 OSS 的上传信息，返回预签名URL等
     *
     * <p>说明：</p>
     * <ul>
     *   <li>只负责生成预签名URL和存储路径，不直接接收文件内容</li>
     *   <li>前端拿到URL后使用 HTTP PUT 直传到 OSS</li>
     *   <li>当前未实现 OSS 端分片上传，只支持单次直传；但在请求/响应中预留了扩展字段</li>
     * </ul>
     */
    @ApiOperation(value = "初始化直传OSS上传", notes = "返回预签名URL和存储路径，前端据此直传到OSS")
    @PostMapping("/direct/init")
    public ApiResponse<DirectOssUploadInitResponse> initDirectUpload(
            @ApiParam(value = "直传初始化请求参数", required = true)
            @RequestBody @Valid DirectOssUploadInitRequest request) {

        try {
            DirectOssUploadInitResponse response = directOssUploadService.initDirectUpload(request);
            return ApiResponse.success(response, "初始化成功");
        } catch (IllegalArgumentException e) {
            log.warn("直传OSS初始化参数错误: {}", e.getMessage());
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            log.error("直传OSS初始化失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "直传OSS初始化失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "直传完成确认", notes = "文件上传至OSS后调用，写入资源/附件/课程等业务表")
    @PostMapping("/direct/confirm")
    public ApiResponse<DirectOssUploadConfirmResponse> confirmDirectUpload(
            @ApiParam(value = "直传确认请求参数", required = true)
            @RequestBody @Valid DirectOssUploadConfirmRequest request) {

        try {
            DirectOssUploadConfirmResponse response = directOssUploadService.confirmDirectUpload(request);
            return ApiResponse.success(response, "确认成功");
        } catch (IllegalArgumentException e) {
            log.warn("直传OSS确认参数错误: {}", e.getMessage());
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            log.error("直传OSS确认失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "直传OSS确认失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "初始化分片上传", notes = "返回上传任务ID和分片信息，用于大文件分片上传")
    @PostMapping("/direct/multipart/init")
    public ApiResponse<DirectOssMultipartInitResponse> initMultipartUpload(
            @ApiParam(value = "分片上传初始化请求参数", required = true)
            @RequestBody @Valid DirectOssMultipartInitRequest request) {

        try {
            DirectOssMultipartInitResponse response = directOssMultipartService.initMultipartUpload(request);
            return ApiResponse.success(response, "初始化成功");
        } catch (IllegalArgumentException e) {
            log.warn("分片上传初始化参数错误: {}", e.getMessage());
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            log.error("分片上传初始化失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "分片上传初始化失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "获取分片预签名URL", notes = "为每个分片生成预签名上传URL")
    @PostMapping("/direct/multipart/chunk/url")
    public ApiResponse<DirectOssMultipartChunkUrlResponse> getChunkPresignedUrl(
            @ApiParam(value = "获取分片URL请求参数", required = true)
            @RequestBody @Valid DirectOssMultipartChunkUrlRequest request) {

        try {
            DirectOssMultipartChunkUrlResponse response = directOssMultipartService.getChunkPresignedUrl(request);
            return ApiResponse.success(response, "获取分片URL成功");
        } catch (IllegalArgumentException e) {
            log.warn("获取分片URL参数错误: {}", e.getMessage());
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            log.error("获取分片URL失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取分片URL失败: " + e.getMessage());
        }
    }

    @ApiOperation(value = "完成分片上传", notes = "合并所有分片，完成文件上传")
    @PostMapping("/direct/multipart/complete")
    public ApiResponse<DirectOssMultipartCompleteResponse> completeMultipartUpload(
            @ApiParam(value = "完成分片上传请求参数", required = true)
            @RequestBody @Valid DirectOssMultipartCompleteRequest request) {

        try {
            DirectOssMultipartCompleteResponse response = directOssMultipartService.completeMultipartUpload(request);
            if (response.getSuccess()) {
                return ApiResponse.success(response, "分片上传完成");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, response.getMessage());
            }
        } catch (IllegalArgumentException e) {
            log.warn("完成分片上传参数错误: {}", e.getMessage());
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            log.error("完成分片上传失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "完成分片上传失败: " + e.getMessage());
        }
    }
}


