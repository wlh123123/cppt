package com.airp.controller.common;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.upload.MergeChunksRequest;
import com.airp.model.dto.request.upload.UploadCheckRequest;
import com.airp.model.dto.response.upload.FileUploadResult;
import com.airp.service.biz.upload.CommonFileUploadService;
import com.airp.service.biz.upload.ResumableUploadService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * FileUploadController
 * 
 * <p>通用文件上传控制器，用于课程封面、视频、用户头像等非资源库文件的上传</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/01/17
 */
@Api(tags = "通用文件上传")
@RestController
@RequestMapping("/api/common/upload")
public class FileUploadController {
    
    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);
    
    @Autowired
    private CommonFileUploadService uploadService;
    
    @Autowired
    private ResumableUploadService resumableUploadService;
    
    /**
     * 上传课程封面
     * 
     * @param file 文件
     * @param courseId 课程ID（可选）
     * @return 上传结果
     */
    @PostMapping("/course/cover")
    @ApiOperation("上传课程封面")
    public ApiResponse<FileUploadResult> uploadCourseCover(
            @ApiParam(value = "封面图片文件", required = true) @RequestParam("file") MultipartFile file,
            @ApiParam(value = "课程ID（可选）") @RequestParam(value = "courseId", required = false) Long courseId) {
        
        try {
            log.info("接收到课程封面上传请求，courseId={}, 文件名={}", courseId, file.getOriginalFilename());
            
            FileUploadResult result = uploadService.uploadCourseCover(courseId, file);
            
            log.info("课程封面上传成功，URL={}", result.getUrl());
            return ApiResponse.success(result);
            
        } catch (IllegalArgumentException e) {
            log.warn("课程封面上传验证失败: {}", e.getMessage());
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            log.error("课程封面上传失败", e);
            return ApiResponse.error(ResponseCode.FILE_UPLOAD_ERROR, "文件上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传宣传视频
     * 
     * @param file 文件
     * @param courseId 课程ID（可选）
     * @return 上传结果
     */
    @PostMapping("/course/video")
    @ApiOperation("上传宣传视频")
    public ApiResponse<FileUploadResult> uploadCourseVideo(
            @ApiParam(value = "视频文件", required = true) @RequestParam("file") MultipartFile file,
            @ApiParam(value = "课程ID（可选）") @RequestParam(value = "courseId", required = false) Long courseId) {
        
        try {
            log.info("接收到宣传视频上传请求，courseId={}, 文件名={}, 大小={}MB", 
                    courseId, file.getOriginalFilename(), file.getSize() / 1024 / 1024);
            
            FileUploadResult result = uploadService.uploadCourseVideo(courseId, file);
            
            log.info("宣传视频上传成功，URL={}", result.getUrl());
            return ApiResponse.success(result);
            
        } catch (IllegalArgumentException e) {
            log.warn("宣传视频上传验证失败: {}", e.getMessage());
            return ApiResponse.error(ResponseCode.PARAM_ERROR, e.getMessage());
        } catch (Exception e) {
            log.error("宣传视频上传失败", e);
            return ApiResponse.error(ResponseCode.FILE_UPLOAD_ERROR, "视频上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除课程封面
     * 
     * @param coverUrl 封面URL
     * @return 操作结果
     */
    @DeleteMapping("/course/cover")
    @ApiOperation("删除课程封面")
    public ApiResponse<Boolean> deleteCourseCover(
            @ApiParam(value = "封面URL", required = true) @RequestParam("coverUrl") String coverUrl) {
        
        try {
            log.info("接收到删除课程封面请求，URL={}", coverUrl);
            
            boolean success = uploadService.deleteCourseCover(coverUrl);
            
            if (success) {
                log.info("课程封面删除成功");
                return ApiResponse.success(true, "删除成功");
            } else {
                log.warn("课程封面删除失败");
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败");
            }
            
        } catch (Exception e) {
            log.error("删除课程封面异常", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 删除宣传视频
     * 
     * @param videoUrl 视频URL
     * @return 操作结果
     */
    @DeleteMapping("/course/video")
    @ApiOperation("删除宣传视频")
    public ApiResponse<Boolean> deleteCourseVideo(
            @ApiParam(value = "视频URL", required = true) @RequestParam("videoUrl") String videoUrl) {
        
        try {
            log.info("接收到删除宣传视频请求，URL={}", videoUrl);
            
            boolean success = uploadService.deleteCourseVideo(videoUrl);
            
            if (success) {
                log.info("宣传视频删除成功");
                return ApiResponse.success(true, "删除成功");
            } else {
                log.warn("宣传视频删除失败");
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败");
            }
            
        } catch (Exception e) {
            log.error("删除宣传视频异常", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查已上传的分片（断点续传）
     * 
     * <p>如果任务不存在，会自动创建任务。返回已上传的分片索引列表和任务编码。</p>
     * 
     * @param request 检查请求（包含文件名、文件大小、业务类型等信息）
     * @return 已上传的分片索引列表和任务编码
     */
    @ApiOperation(value = "检查已上传的分片", notes = "断点续传：检查已上传的分片，如果任务不存在则自动创建。返回已上传的分片索引列表和任务编码")
    @PostMapping("/task/check")
    public ApiResponse<Map<String, Object>> checkUploadedChunks(@RequestBody @Valid UploadCheckRequest request) {
        try {
            // 检查并创建任务（如果不存在）
            String taskCode = resumableUploadService.checkAndCreateTask(
                    request.getFileName(),
                    request.getFileSize(),
                    request.getBusinessType(),
                    request.getBusinessId(),
                    request.getFolderId()
            );
            
            // 查询已上传的分片
            List<Integer> uploadedChunks = resumableUploadService.checkUploadedChunks(
                    request.getFileName(),
                    request.getFileSize()
            );
            
            Map<String, Object> result = new HashMap<>();
            result.put("taskCode", taskCode);
            result.put("uploadedChunks", uploadedChunks);
            
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            log.error("检查已上传分片失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "检查失败: " + e.getMessage());
        }
    }
    
    /**
     * 上传单个分片（断点续传）
     * 
     * <p>如果任务不存在，会自动创建任务。需要提供文件名和文件大小用于任务创建。</p>
     * 
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @param businessType 业务类型（resource=资源管理，course=课程视频，attachment=附件）
     * @param businessId 业务ID（可选）
     * @param folderId 文件夹ID（可选）
     * @param chunkIndex 分片索引
     * @param file 分片文件
     * @return 上传结果（包含任务编码）
     */
    @ApiOperation(value = "上传单个分片", notes = "断点续传：上传单个分片文件，保存到临时目录。如果任务不存在会自动创建")
    @PostMapping("/task/chunk")
    public ApiResponse<Map<String, Object>> uploadChunk(
            @ApiParam(value = "文件名", required = true) @RequestParam("fileName") @NotBlank(message = "文件名不能为空") String fileName,
            @ApiParam(value = "文件大小", required = true) @RequestParam("fileSize") @NotNull(message = "文件大小不能为空") Long fileSize,
            @ApiParam(value = "业务类型", required = true) @RequestParam("businessType") @NotBlank(message = "业务类型不能为空") String businessType,
            @ApiParam(value = "业务ID") @RequestParam(value = "businessId", required = false) Long businessId,
            @ApiParam(value = "文件夹ID") @RequestParam(value = "folderId", required = false) Long folderId,
            @ApiParam(value = "分片索引", required = true) @RequestParam("chunkIndex") @NotNull(message = "分片索引不能为空") @Min(value = 0, message = "分片索引必须大于等于0") Integer chunkIndex,
            @ApiParam(value = "分片文件", required = true) @RequestParam("file") @NotNull(message = "文件不能为空") MultipartFile file) {
        
        try {
            // 检查并创建任务（如果不存在）
            String taskCode = resumableUploadService.checkAndCreateTask(
                    fileName,
                    fileSize,
                    businessType,
                    businessId,
                    folderId
            );
            
            // 上传分片
            boolean success = resumableUploadService.uploadChunk(taskCode, chunkIndex, file);
            
            if (success) {
                Map<String, Object> result = new HashMap<>();
                result.put("taskCode", taskCode);
                result.put("message", "分片上传成功");
                return ApiResponse.success(result);
            } else {
                return ApiResponse.error(ResponseCode.FILE_UPLOAD_ERROR, "分片上传失败");
            }
        } catch (Exception e) {
            log.error("分片上传失败", e);
            return ApiResponse.error(ResponseCode.FILE_UPLOAD_ERROR, "分片上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 合并分片（断点续传）
     * 
     * <p>资源类型：合并成功后创建资源记录，由定时任务异步上传OSS，返回taskCode</p>
     * <p>附件类型：合并成功后创建附件记录，由定时任务异步上传OSS，返回attachmentId</p>
     * <p>非资源/附件类型（如课程视频）：合并成功后立即同步上传OSS，返回OSS地址</p>
     * 
     * @param request 合并请求
     * @return 资源类型返回taskCode和提示信息，附件类型返回attachmentId和提示信息，非资源/附件类型返回OSS地址（FileUploadResult格式）
     */
    @ApiOperation(value = "合并分片", notes = "断点续传：资源/附件类型由定时任务异步上传OSS，非资源/附件类型立即同步上传OSS并返回地址")
    @PostMapping("/task/merge")
    public ApiResponse<?> mergeChunks(@RequestBody @Valid MergeChunksRequest request) {
        try {
            Object mergeResult = resumableUploadService.mergeChunks(request.getTaskCode(), request.getBusinessType());
            
            // 根据业务类型直接判断返回格式
            if ("resource".equals(request.getBusinessType())) {
                // 资源类型：返回taskCode和提示信息
                String taskCode = (String) mergeResult;
                Map<String, Object> result = new HashMap<>();
                result.put("taskCode", taskCode);
                result.put("message", "分片合并成功，文件正在后台上传到OSS，请稍后刷新页面查看");
                
                return ApiResponse.success(result, "分片合并成功");
            } else if ("attachment".equals(request.getBusinessType())) {
                // 附件类型：返回attachmentId和提示信息
                @SuppressWarnings("unchecked")
                Map<String, Object> resultMap = (Map<String, Object>) mergeResult;
                Map<String, Object> result = new HashMap<>();
                result.put("attachmentId", resultMap.get("attachmentId"));
                result.put("message", resultMap.get("message"));
                
                return ApiResponse.success(result, "分片合并成功");
            } else {
                // 非资源/附件类型：返回FileUploadResult格式（OSS地址）
                @SuppressWarnings("unchecked")
                Map<String, Object> resultMap = (Map<String, Object>) mergeResult;
                FileUploadResult fileResult = new FileUploadResult(
                        (String) resultMap.get("url"),
                        (String) resultMap.get("fileName"),
                        (Long) resultMap.get("fileSize"),
                        (String) resultMap.get("storagePath")
                );
                return ApiResponse.success(fileResult, "上传成功");
            }
        } catch (Exception e) {
            log.error("合并分片失败", e);
            return ApiResponse.error(ResponseCode.FILE_UPLOAD_ERROR, "合并分片失败: " + e.getMessage());
        }
    }
    
    /**
     * 查询上传任务状态
     * 
     * @param taskCode 任务编码
     * @return 任务状态信息
     */
    @ApiOperation(value = "查询上传任务状态", notes = "根据任务编码查询上传任务的状态信息")
    @GetMapping("/task/status/{taskCode}")
    public ApiResponse<Map<String, Object>> getTaskStatus(
            @ApiParam(value = "任务编码", required = true) @PathVariable("taskCode") @NotBlank(message = "任务编码不能为空") String taskCode) {
        try {
            Map<String, Object> taskInfo = resumableUploadService.getTaskStatus(taskCode);
            
            if (taskInfo == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "任务不存在: " + taskCode);
            }
            
            return ApiResponse.success(taskInfo, "查询成功");
        } catch (Exception e) {
            log.error("查询任务状态失败: taskCode={}", taskCode, e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败: " + e.getMessage());
        }
    }
}
















