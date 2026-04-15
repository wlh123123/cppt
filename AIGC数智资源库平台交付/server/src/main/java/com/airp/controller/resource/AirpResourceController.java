package com.airp.controller.resource;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.http.HttpServletResponse;

import com.airp.model.dto.request.resource.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.airp.common.annotation.LogRecord;
import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.entity.resource.AirpResource;
import com.airp.model.dto.response.resource.ResourceDetailVO;
import com.airp.model.dto.response.common.UserInfoVO;
import com.airp.common.utils.VOConverterUtils;
import org.springframework.beans.BeanUtils;
import com.airp.model.dto.request.upload.UploadCheckRequest;
import com.airp.model.dto.request.upload.MergeRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.resource.ResourceOperationResultVO;
import com.airp.model.dto.response.resource.ResourceListItemVO;
import com.airp.model.dto.response.resource.ResourceItemVO;
import com.airp.model.dto.response.upload.UploadCheckResponse;

import org.springframework.validation.annotation.Validated;
import com.airp.service.biz.resource.AirpResourceServiceImpl;
import com.airp.service.biz.resource.AirpResourceFolderServiceImpl;
import com.airp.common.utils.SecurityUtils;
import com.airp.config.FileTypeProperties;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;

/**
 * AirpResourceController
 * 
 * <p>资源管理：上传、下载、查询、删除等资源文件操作。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "资源管理")
@RestController
@RequestMapping("/api/resource")
@Validated
public class AirpResourceController
{
    private static final Logger log = LoggerFactory.getLogger(AirpResourceController.class);

    @Autowired
    private AirpResourceServiceImpl airpResourceService;
    
    @Autowired
    private AirpResourceFolderServiceImpl airpResourceFolderService;

    @Autowired
    private FileTypeProperties fileTypeProperties;

    /**
     * 临时文件目录（用于断点续传）
     */
    @Value("${java.io.tmpdir:${user.home}/tmp}")
    private String tempPath;

    /**
     * 用于跟踪文件上传进度（文件哈希 -> 已上传分片索引集合）
     */
    private final ConcurrentHashMap<String, Set<Integer>> fileUploadStatus = new ConcurrentHashMap<>();

    /**
     * Content-Type 映射表（静态初始化，高效查找）
     */
    private static final Map<String, String> CONTENT_TYPE_MAP = createContentTypeMap();

    /**
     * 默认 Content-Type
     */
    private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";

    /**
     * 创建文件类型到 Content-Type 的映射表
     */
    private static Map<String, String> createContentTypeMap() {
        Map<String, String> map = new HashMap<>();

        // 文档类型
        map.put("pdf", "application/pdf");
        map.put("doc", "application/msword");
        map.put("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        map.put("xls", "application/vnd.ms-excel");
        map.put("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        map.put("ppt", "application/vnd.ms-powerpoint");
        map.put("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation");
        map.put("txt", "text/plain");
        map.put("csv", "text/csv");
        map.put("xml", "application/xml");
        map.put("json", "application/json");

        // 图片类型
        map.put("jpg", "image/jpeg");
        map.put("jpeg", "image/jpeg");
        map.put("png", "image/png");
        map.put("gif", "image/gif");
        map.put("bmp", "image/bmp");
        map.put("webp", "image/webp");
        map.put("svg", "image/svg+xml");
        map.put("ico", "image/x-icon");

        // 视频类型
        map.put("mp4", "video/mp4");
        map.put("avi", "video/x-msvideo");
        map.put("mov", "video/quicktime");
        map.put("wmv", "video/x-ms-wmv");
        map.put("flv", "video/x-flv");
        map.put("webm", "video/webm");

        // 音频类型
        map.put("mp3", "audio/mpeg");
        map.put("wav", "audio/wav");
        map.put("ogg", "audio/ogg");
        map.put("aac", "audio/aac");
        map.put("flac", "audio/flac");

        // 压缩文件
        map.put("zip", "application/zip");
        map.put("rar", "application/x-rar-compressed");
        map.put("7z", "application/x-7z-compressed");
        map.put("tar", "application/x-tar");
        map.put("gz", "application/gzip");

        return map;
    }

    /**
     * 统一查询资源列表（支持分页、排序、多条件过滤）
     * 
     * <p><b>此接口整合了以下所有查询场景：</b></p>
     * <ul>
     *   <li>基础列表查询：不传任何条件，查询全部资源</li>
     *   <li>我的上传：createdByMe=true</li>
     *   <li>待审核资源：auditStatus=0</li>
     *   <li>已归档资源：archived=true</li>
     *   <li>关键词搜索：keyword=xxx</li>
     *   <li>指定文件夹：folderId=xxx</li>
     *   <li>指定文件类型：fileType=pdf</li>
     * </ul>
     * 
     * <p><b>排序示例：</b></p>
     * <ul>
     *   <li>最近修改：sortField=updateTime&sortOrder=1</li>
     *   <li>最大文件：sortField=fileSize&sortOrder=1</li>
     *   <li>文件名A-Z：sortField=resourceName&sortOrder=0</li>
     * </ul>
     * 
     * @param query 查询条件（支持分页、排序、过滤）
     * @return 分页结果
     */
    @ApiOperation(
        value = "统一查询资源列表", 
        notes = "支持分页、排序、多条件过滤。整合了我的上传、待审核、已归档、搜索等所有查询场景。"
    )
    @GetMapping("/resources")
    public ApiResponse<PageResult<ResourceListItemVO>> getResources(@Validated ResourceQueryRequest query)
    {
        try {
            // 调用服务层统一查询
            PageResult<ResourceListItemVO> result = airpResourceService.queryResources(query);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }
    

    /**
     * 查询资源项目列表（文件夹+文件混合列表，用于资源中心主界面）
     * 
     * <p><b>此接口返回混合列表：</b></p>
     * <ul>
     *   <li>包含文件夹和文件（通过item_type区分）</li>
     *   <li>文件夹优先显示（排在前面）</li>
     *   <li>支持层级浏览（通过folderId指定父文件夹）</li>
     *   <li>支持排序：按文件名、文件大小、最近修改等</li>
     *   <li>支持搜索：关键词模糊匹配</li>
     * </ul>
     * 
     * <p><b>与 /resources 的区别：</b></p>
     * <ul>
     *   <li>/items：返回文件夹+文件混合列表，用于资源中心主界面浏览</li>
     *   <li>/resources：返回纯文件列表，用于我的上传、待审核、搜索等场景</li>
     * </ul>
     * 
     * @param libraryId 资源库id
     * @param query 查询条件（支持分页、排序、过滤）
     * @return 混合列表结果（文件夹在前，文件在后）
     */
    @ApiOperation(
        value = "查询资源项目列表（混合列表）", 
        notes = "返回文件夹+文件混合列表，文件夹优先显示。支持分页、排序、搜索。用于资源中心主界面。"
    )
    @GetMapping("/items/{libraryId}")
    public ApiResponse<PageResult<ResourceItemVO>> getResourceItems(
            @PathVariable @ApiParam("资源库ID") @NotNull(message = "资源库ID不能为空") Long libraryId,
            @Validated ResourceItemsQueryRequest query) {
        try {
            // 调用服务层查询混合列表
            PageResult<ResourceItemVO> result = airpResourceService.queryResourceItems(libraryId, query);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取文件类型配置列表
     * 
     * <p>返回所有可用的文件类型配置，供前端筛选使用</p>
     * 
     * @return 文件类型列表
     */
    @ApiOperation(value = "获取文件类型配置", notes = "返回所有文件类型配置，包含显示名称、类型代码、扩展名等信息")
    @GetMapping("/file-types")
    public ApiResponse<List<Map<String, Object>>> getFileTypes() {
        try {
            List<Map<String, Object>> fileTypes = new java.util.ArrayList<>();
            
            if (fileTypeProperties.getFileTypes() != null) {
                for (FileTypeProperties.FileType fileType : fileTypeProperties.getFileTypes()) {
                    Map<String, Object> typeInfo = new HashMap<>();
                    typeInfo.put("name", fileType.getName());
                    typeInfo.put("code", fileType.getCode());
                    typeInfo.put("extensions", fileType.getExtensions());
                    typeInfo.put("category", fileType.getCategory());
                    fileTypes.add(typeInfo);
                }
            }
            
            return ApiResponse.success(fileTypes, "获取文件类型配置成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取文件类型配置失败：" + e.getMessage());
        }
    }

    /**
     * 资源库概览：每个资源库的资源总数与最近资源时间
     */
    @ApiOperation("资源库概览：每个资源库资源总数与最近资源时间")
    @GetMapping("/library/overview")
    public ApiResponse<Object> getLibraryOverview() {
        try {
            List<Map<String, Object>> list = airpResourceService.getLibraryOverview();
            // 统一响应格式：{ code, data, total }
            Map<String, Object> resp = new HashMap<>();
            resp.put("total", list != null ? list.size() : 0);
            resp.put("rows", list);
            return ApiResponse.success(resp, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 获取资源文件详细信息
     */
	@ApiOperation("获取资源文件详细信息")
	@GetMapping(value = "/detail/{resourceId}")
	public ApiResponse<ResourceDetailVO> getInfo(@ApiParam("资源ID") @PathVariable("resourceId") @NotNull(message = "资源ID不能为空") Long resourceId)
	{
		try {
			AirpResource airpResource = airpResourceService.selectAirpResourceByResourceId(resourceId);
			if (airpResource == null) {
				return ApiResponse.error(ResponseCode.NOT_FOUND, "资源不存在");
			}
			
            // 组装详情VO（继承 BaseResponseVO）：先拷贝通用字段
			ResourceDetailVO vo = new ResourceDetailVO();
			BeanUtils.copyProperties(airpResource, vo);
			
            // 设置是否收藏（根据当前用户）
            boolean favorited = airpResourceService.isResourceFavoritedByCurrentUser(resourceId);
            vo.setIsFavorite(favorited ? "1" : "0");

            // 审核人
			if (airpResource.getAuditBy() != null || airpResource.getAuditUser() != null) {
				UserInfoVO auditBy = new UserInfoVO();
				auditBy.setUserId(airpResource.getAuditBy());
				auditBy.setUserName(airpResource.getAuditUser());
				vo.setAuditBy(auditBy);
			}
			// 审核时间
			if (airpResource.getAuditTime() != null) {
				java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				vo.setAuditTime(sdf.format(airpResource.getAuditTime()));
			}
			// 知识库同步时间
			if (airpResource.getKnowledgeBaseSyncTime() != null) {
				java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				vo.setKnowledgeBaseSyncTime(sdf.format(airpResource.getKnowledgeBaseSyncTime()));
			}
			
			// 转换创建/更新审计字段
			VOConverterUtils.convertAuditFields(
				vo,
				airpResource.getCreateBy(),
				airpResource.getCreateUser(),
				airpResource.getCreateTime(),
				airpResource.getUpdateBy(),
				airpResource.getUpdateUser(),
				airpResource.getUpdateTime()
			);
			
			return ApiResponse.success(vo, "获取资源文件详细信息成功");
		} catch (Exception e) {
			return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取资源文件详细信息失败：" + e.getMessage());
		}
	}

    /**
     * 新增资源文件
     */
    @Deprecated
    @LogRecord(value = "新增资源文件", logParams = true, logResult = true)
    @ApiOperation("新增资源文件")
    @PostMapping
    public ApiResponse<Void> add(@RequestBody AirpResource airpResource)
    {
        try {
            int result = airpResourceService.insertAirpResource(airpResource);
            return result > 0 ? ApiResponse.success("新增资源文件成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增资源文件失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增资源文件失败：" + e.getMessage());
        }
    }

    /**
     * 修改资源文件
     */
    @Deprecated
    @LogRecord(value = "修改资源文件", logParams = true, logResult = true)
    @ApiOperation("修改资源文件")
    @PutMapping
    public ApiResponse<Void> edit(@RequestBody AirpResource airpResource)
    {
        try {
            int result = airpResourceService.updateAirpResource(airpResource);
            return result > 0 ? ApiResponse.success("修改资源文件成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改资源文件失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改资源文件失败：" + e.getMessage());
        }
    }

    /**
     * 删除资源文件（新版，支持单个和批量）
     * @deprecated 已废弃，请使用统一资源操作接口 POST /api/resource/operate?action=delete
     */
    @Deprecated
    @LogRecord(value = "删除资源文件", logParams = true, logResult = true)
    @ApiOperation(value = "删除资源文件（支持单个和批量）", notes = "已废弃，请使用统一资源操作接口 POST /api/resource/operate?action=delete")
    @DeleteMapping("/resources")
    public ApiResponse<Void> deleteResources(@RequestBody @Valid DeleteResourceRequest request)
    {
        try {
            Long[] resourceIds = request.getResourceIds().toArray(new Long[0]);
            int result = airpResourceService.deleteAirpResourceByResourceIds(resourceIds);
            return result > 0 ? ApiResponse.success("删除资源文件成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除资源文件失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除资源文件失败：" + e.getMessage());
        }
    }
    

    /**
     * 资源状态修改
     */
    @Deprecated
    @LogRecord(value = "修改资源状态", logParams = true, logResult = true)
    @ApiOperation("资源状态修改")
    @PutMapping("/changeStatus")
    public ApiResponse<Void> changeStatus(@RequestBody AirpResource airpResource)
    {
        try {
            // TODO: 获取当前用户名
            int result = airpResourceService.updateAirpResourceStatus(airpResource);
            return result > 0 ? ApiResponse.success("资源状态修改成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "资源状态修改失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "资源状态修改失败：" + e.getMessage());
        }
    }

    /**
     * 导出资源文件列表
     */
    @ApiOperation("导出资源文件列表")
    @PostMapping("/export")
    public void export(HttpServletResponse response, AirpResource airpResource)
    {
        try {
            List<AirpResource> list = airpResourceService.selectAirpResourceList(airpResource);
            // TODO: 实现Excel导出逻辑
            // ExcelUtil<AirpResource> util = new ExcelUtil<AirpResource>(AirpResource.class);
            // util.exportExcel(response, list, "资源文件数据");
        } catch (Exception e) {
            // 处理导出异常
        }
    }

    /**
     * 文件上传
     */
    @LogRecord(value = "文件上传", logParams = true, logResult = true, slowThreshold = 5000L)
    @ApiOperation("文件上传")
    @PostMapping("/upload")
    public ApiResponse<Object> upload(@RequestParam("file") @NotNull(message = "文件不能为空") MultipartFile file,
                                     @RequestParam("libraryId") @NotNull(message = "资源库ID不能为空") Long libraryId,
                                     @RequestParam(value = "folderId", required = false) Long folderId) {
        try {
            // 调用服务层上传文件
            AirpResource resource = airpResourceService.uploadFile(file, libraryId, folderId);
            
            Map<String, Object> result = new HashMap<>();
            result.put("resourceId", resource.getResourceId());
            result.put("fileName", resource.getResourceName());
            result.put("fileSize", resource.getFileSize());
            result.put("filePath", resource.getFilePath());
            result.put("resourceLibraryId", resource.getResourceLibraryId());
            result.put("folderId", resource.getFolderId());
            
            return ApiResponse.success(result, "文件上传成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "文件上传失败：" + e.getMessage());
        }
    }

    /**
     * 切换收藏状态
     * @deprecated 已废弃，请使用批量收藏接口 PUT /api/resource/resources/favorite
     */
    @Deprecated
    @ApiOperation(value = "切换收藏状态", notes = "已废弃，请使用批量收藏接口 PUT /api/resource/resources/favorite")
    @PutMapping("/favorite")
    public ApiResponse<Void> toggleFavorite(@RequestBody Map<String, Object> request) {
        try {
            Long resourceId = Long.valueOf(request.get("resourceId").toString());
            String isFavorite = request.get("isFavorite").toString();
            
            // 调用服务层更新收藏状态
            int result = airpResourceService.updateFavoriteStatus(resourceId, isFavorite);
            if (result > 0) {
                return ApiResponse.success("收藏状态切换成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "收藏状态切换失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "收藏状态切换失败：" + e.getMessage());
        }
    }

    /**
     * 批量收藏/取消收藏资源（新版，支持单个和批量）
     * 
     * <p><b>此接口整合了以下所有场景：</b></p>
     * <ul>
     *   <li>单个收藏：resourceIds=[单个ID], favorite=true</li>
     *   <li>批量收藏：resourceIds=[多个ID], favorite=true</li>
     *   <li>单个取消收藏：resourceIds=[单个ID], favorite=false</li>
     *   <li>批量取消收藏：resourceIds=[多个ID], favorite=false</li>
     * </ul>
     * 
     * @param request 收藏请求（包含资源ID列表和收藏状态）
     * @return 操作结果
     */
    @LogRecord(value = "批量收藏/取消收藏资源", logParams = true, logResult = true)
    @ApiOperation(value = "批量收藏/取消收藏资源", notes = "支持单个和批量收藏/取消收藏。favorite=true表示收藏（插入记录），false表示取消收藏（删除记录）")
    @PutMapping("/resources/favorite")
    public ApiResponse<Void> batchFavorite(@RequestBody @Valid FavoriteResourceRequest request) {
        try {
            Long userId = SecurityUtils.getUserId();
            
            // 调用 Service 层处理批量收藏逻辑
            Map<String, Object> result = airpResourceService.batchFavoriteResources(
                    request.getResourceIds(), 
                    request.getFavorite(), 
                    userId
            );
            
            Boolean success = (Boolean) result.get("success");
            String message = (String) result.get("message");
            
            if (success) {
                return ApiResponse.success(message);
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, message);
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "操作失败：" + e.getMessage());
        }
    }

    /**
     * 下载资源文件（返回OSS URL）
     */
    @ApiOperation("下载资源文件（返回OSS URL）")
    @GetMapping("/download/{resourceId}")
    public ApiResponse<Map<String, String>> download(@PathVariable @NotNull(message = "资源ID不能为空") Long resourceId) {
        try {
            // 调用服务层获取下载URL
            Map<String, String> result = airpResourceService.getResourceDownloadUrl(resourceId);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "资源不存在或无法生成下载URL");
            }
            
            return ApiResponse.success(result, "获取下载URL成功");
        } catch (Exception e) {
            log.error("获取下载URL失败: resourceId={}, error={}", resourceId, e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取下载URL失败：" + e.getMessage());
        }
    }

    /**
     * 重命名资源（新版，简化参数）
     */
    @LogRecord(value = "重命名资源", logParams = true, logResult = true)
    @ApiOperation("重命名资源")
    @PutMapping("/resources/{resourceId}/name")
    public ApiResponse<Void> renameResource(
            @ApiParam("资源ID") @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @RequestBody @Valid RenameResourceRequest request) {
        try {
            // 查询资源以获取必要信息
            AirpResource resource = airpResourceService.selectAirpResourceByResourceId(resourceId);
            if (resource == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "资源不存在");
            }
            
            // 调用服务层重命名文件（传入必要参数即可）
            int result = airpResourceService.renameFile(
                resourceId,
                // 从数据库查询的旧名称
                resource.getResourceName(),
                // 新名称
                request.getName(),
               // 从数据库查询的资源库类型
                resource.getResourceLibraryId()
            );
            
            if (result > 0) {
                return ApiResponse.success("重命名成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "重命名失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "重命名失败：" + e.getMessage());
        }
    }
    
    
    /**
     * 统一的资源操作接口（移动/复制/删除，支持单个和批量，支持混合文件和文件夹）
     * 
     * <p><b>此接口整合了以下所有操作：</b></p>
     * <ul>
     *   <li>单个移动：action=move, resources=[单个资源]</li>
     *   <li>批量移动：action=move, resources=[多个资源]</li>
     *   <li>单个复制：action=copy, resources=[单个资源]</li>
     *   <li>批量复制：action=copy, resources=[多个资源]</li>
     *   <li>单个删除：action=delete, resources=[单个资源]</li>
     *   <li>批量删除：action=delete, resources=[多个资源]</li>
     *   <li>混合操作：resources中可以同时包含文件和文件夹</li>
     * </ul>
     * 
     * <p><b>注意事项：</b></p>
     * <ul>
     *   <li>移动和复制操作需要提供targetFolderId、targetLibraryId、sourceLibraryId</li>
     *   <li>删除操作不需要提供目标位置参数</li>
     * </ul>
     * 
     * @param request 操作请求（包含action、resources、目标位置等）
     * @return 操作结果（包含成功/失败详情）
     */
    @LogRecord(value = "资源操作（移动/复制/删除）", logParams = true, logResult = true)
    @ApiOperation(
        value = "统一资源操作接口（移动/复制/删除）", 
        notes = "支持单个和批量，支持同时操作文件和文件夹。action可选：move移动、copy复制、delete删除"
    )
    @PostMapping("/operate")
    public ApiResponse<ResourceOperationResultVO> operateResources(
            @RequestBody @Validated ResourceOperationRequest request) {
        try {
            // 验证并补全目标文件夹ID（Service 层处理）
            String validationError = airpResourceService.validateAndCompleteTargetFolder(request);
            if (validationError != null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, validationError);
            }

            // 执行资源操作（Service 层处理）
            ResourceOperationResultVO result = airpResourceService.executeResourceOperation(request);

            // 返回结果
            String actionName;
            switch (request.getAction()) {
                case "move": actionName = "移动"; break;
                case "copy": actionName = "复制"; break;
                case "delete": actionName = "删除"; break;
                default: actionName = "操作";
            }
            String message = String.format("%s完成：成功%d个，失败%d个",
                    actionName, result.getSuccessCount(), result.getFailCount());

            return ApiResponse.success(result, message);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "操作失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取文件预览流
     */
    @ApiOperation("获取文件预览流")
    @GetMapping("/preview/{resourceId}")
    public void previewFile(@PathVariable @NotNull(message = "资源ID不能为空") Long resourceId, 
                           @RequestParam(required = false) String type,
                           HttpServletResponse response) {
        try {
            // 调用 Service 层获取预览流信息
            Map<String, Object> previewInfo = airpResourceService.getFilePreviewStreamInfo(resourceId);
            
            if (previewInfo == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "资源不存在或无法获取预览流");
                return;
            }

            // 获取预览信息
            InputStream fileStream = (InputStream) previewInfo.get("stream");
            String fileName = (String) previewInfo.get("fileName");
            String contentType = (String) previewInfo.get("contentType");
            Long fileSize = (Long) previewInfo.get("fileSize");
            String disposition = (String) previewInfo.get("disposition");

            // 设置响应头
            response.setContentType(contentType);
            response.setHeader("Content-Disposition", disposition + "; filename=\"" + 
                java.net.URLEncoder.encode(fileName, "UTF-8") + "\"");
            
            if (fileSize != null) {
                response.setContentLengthLong(fileSize);
            }

            // 复制文件流到响应流
            byte[] buffer = new byte[8192];
            int length;
            while ((length = fileStream.read(buffer)) > 0) {
                response.getOutputStream().write(buffer, 0, length);
            }
            
            fileStream.close();
            response.getOutputStream().flush();
            
        } catch (Exception e) {
            try {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "预览失败：" + e.getMessage());
            } catch (Exception ex) {
                // 忽略异常
            }
        }
    }

    /**
     * 获取文件预览URL
     */
    @ApiOperation("获取文件预览URL")
    @GetMapping("/preview/url/{resourceId}")
    public ApiResponse<Map<String, String>> getPreviewUrl(@PathVariable @NotNull(message = "资源ID不能为空") Long resourceId) {
        try {
            // 调用 Service 层获取预览URL
            Map<String, String> result = airpResourceService.getFilePreviewUrl(resourceId);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "资源不存在或无法生成预览URL");
            }
            
            return ApiResponse.success(result, "获取预览URL成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取预览URL失败：" + e.getMessage());
        }
    }

    /**
     * 获取文本文件内容
     */
    @ApiOperation("获取文本文件内容")
    @GetMapping("/content/{resourceId}")
    public ApiResponse<Map<String, String>> getTextContent(@PathVariable @NotNull(message = "资源ID不能为空") Long resourceId) {
        try {
            // 调用 Service 层获取文本内容
            Map<String, String> result = airpResourceService.getTextFileContent(resourceId);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "资源不存在、文件不存在或不是文本文件");
            }
            
            return ApiResponse.success(result, "获取文本内容成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取文本内容失败：" + e.getMessage());
        }
    }

    /**
     * 批量下载资源文件（返回OSS URL列表）
     */
    @ApiOperation("批量下载资源文件（返回OSS URL列表）")
    @PostMapping("/download/batch")
    public ApiResponse<Map<String, Object>> batchDownload(@RequestBody Map<String, Object> request) {
        try {
            log.info("批量下载请求参数: {}", request);
            
            // 解析资源ID参数（Service 层处理）
            Object resourceIdsObj = request.get("resourceIds");
            Long[] resourceIds = airpResourceService.parseBatchDownloadResourceIds(resourceIdsObj);
            
            if (resourceIds == null) {
                log.error("解析资源ID失败");
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "资源ID不能为空或格式错误");
            }
            
            log.info("解析后的资源ID数组，数量: {}", resourceIds.length);
            
            // 调用服务层批量获取下载URL
            Map<String, Object> result = airpResourceService.getBatchDownloadUrls(resourceIds);
            
            if (result == null) {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量获取下载URL失败");
            }
            
            return ApiResponse.success(result, "获取批量下载URL成功");
            
        } catch (Exception e) {
            log.error("批量下载异常: {}, 异常消息: {}", e.getClass().getName(), e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量下载失败：" + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()));
        }
    }
    

    /**
     * 根据文件类型获取 Content-Type
     * 
     * @param fileType 文件类型（如 pdf、jpg、mp4 等）
     * @return Content-Type（如 application/pdf、image/jpeg 等）
     */
    private String getContentType(String fileType) {
        if (fileType == null || fileType.isEmpty()) {
            return DEFAULT_CONTENT_TYPE;
        }
        
        String lowerType = fileType.toLowerCase().trim();
        return CONTENT_TYPE_MAP.getOrDefault(lowerType, DEFAULT_CONTENT_TYPE);
    }

    /**
     * 批量归档/取消归档资源（支持单个和批量）
     * 
     * <p><b>此接口整合了以下所有场景：</b></p>
     * <ul>
     *   <li>单个归档：resourceIds=[单个ID], archived=true</li>
     *   <li>批量归档：resourceIds=[多个ID], archived=true</li>
     *   <li>单个取消归档：resourceIds=[单个ID], archived=false</li>
     *   <li>批量取消归档：resourceIds=[多个ID], archived=false</li>
     * </ul>
     * 
     * @param request 归档请求（包含资源ID列表和归档状态）
     * @return 操作结果
     */
    @LogRecord(value = "批量归档/取消归档资源", logParams = true, logResult = true)
    @ApiOperation(value = "批量归档/取消归档资源", notes = "支持单个和批量归档/取消归档。archived=true表示归档，false表示取消归档。注意：只有审核通过的资源才能归档")
    @PutMapping("/resources/archive")
    public ApiResponse<Void> archiveResources(@RequestBody @Valid ArchiveResourceRequest request)
    {
        try {
            Long currentUserId = SecurityUtils.getUserId();
            String updateBy = String.valueOf(currentUserId);
            
            // 调用 Service 层处理批量归档逻辑
            Map<String, Object> result = airpResourceService.batchArchiveResources(
                    request.getResourceIds(), 
                    request.getArchived(), 
                    updateBy
            );
            
            Boolean success = (Boolean) result.get("success");
            String message = (String) result.get("message");
            Integer notApprovedCount = (Integer) result.get("notApprovedCount");
            
            if (success) {
                return ApiResponse.success(message);
            } else if (notApprovedCount != null && notApprovedCount > 0) {
                return ApiResponse.error(ResponseCode.BUSINESS_ERROR, message);
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, message);
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "操作失败：" + e.getMessage());
        }
    }

    /**
     * 批量审核资源（支持单个和批量）
     * 
     * <p><b>此接口整合了以下所有场景：</b></p>
     * <ul>
     *   <li>单个审核通过：resourceIds=[单个ID], action=approve</li>
     *   <li>批量审核通过：resourceIds=[多个ID], action=approve</li>
     *   <li>单个审核拒绝：resourceIds=[单个ID], action=reject</li>
     *   <li>批量审核拒绝：resourceIds=[多个ID], action=reject</li>
     * </ul>
     * 
     * @param request 审核请求（包含资源ID列表、审核动作和备注）
     * @return 操作结果
     */
    @LogRecord(value = "批量审核资源", logParams = true, logResult = true)
    @ApiOperation(value = "批量审核资源", notes = "支持单个和批量审核。action可选：approve审核通过、reject审核拒绝")
    @PutMapping("/resources/audit")
    public ApiResponse<String> batchAudit(@RequestBody @Valid UnifiedAuditRequest request) {
        try {
            String auditBy = String.valueOf(SecurityUtils.getUserId());
            String auditStatus = request.getAction().getStatusCode();
            
            // 转换为数组调用批量审核
            Long[] resourceIds = request.getResourceIds().toArray(new Long[0]);
            int result = airpResourceService.batchAuditResource(
                resourceIds, 
                auditStatus, 
                auditBy, 
                request.getRemark()
            );
            
            if (result > 0) {
                String actionDesc = request.getAction().getDescription();
                String message = String.format("审核%s成功：共处理%d条记录", actionDesc, result);
                return ApiResponse.success(message);
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "审核失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "审核失败：" + e.getMessage());
        }
    }

    /**
     * 根据标签ID查询被引用的资源列表（分页）
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>查询包含指定标签的所有资源</li>
     *   <li>支持分页</li>
     *   <li>按更新时间倒序排列</li>
     * </ul>
     * 
     * @param tagId 标签ID
     * @param page 页码（默认1）
     * @param pageSize 每页数量（默认20）
     * @return 分页结果
     */
    @ApiOperation(
        value = "根据标签ID查询资源列表", 
        notes = "查询包含指定标签的所有资源，支持分页"
    )
    @GetMapping("/resources/by-tag/{tagId}")
    public ApiResponse<PageResult<ResourceListItemVO>> getResourcesByTagId(
            @ApiParam("标签ID") @PathVariable @NotNull(message = "标签ID不能为空") Long tagId,
            @ApiParam("页码") @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "20") @Min(value = 1, message = "每页数量必须大于0") @Max(value = 100, message = "每页数量不能超过100") Integer pageSize) {
        try {
            PageResult<ResourceListItemVO> result = airpResourceService.queryResourcesByTagIdVO(tagId, page, pageSize);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据编目ID查询被引用的资源列表（分页）
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>查询包含指定编目的所有资源</li>
     *   <li>支持分页</li>
     *   <li>按更新时间倒序排列</li>
     * </ul>
     * 
     * @param catalogId 编目ID
     * @param page 页码（默认1）
     * @param pageSize 每页数量（默认20）
     * @return 分页结果
     */
    @ApiOperation(
        value = "根据编目ID查询资源列表", 
        notes = "查询包含指定编目的所有资源，支持分页"
    )
    @GetMapping("/resources/by-catalog/{catalogId}")
    public ApiResponse<PageResult<ResourceListItemVO>> getResourcesByCatalogId(
            @ApiParam("编目ID") @PathVariable @NotNull(message = "编目ID不能为空") Long catalogId,
            @ApiParam("页码") @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer page,
            @ApiParam("每页数量") @RequestParam(defaultValue = "20") @Min(value = 1, message = "每页数量必须大于0") @Max(value = 100, message = "每页数量不能超过100") Integer pageSize) {
        try {
            PageResult<ResourceListItemVO> result = airpResourceService.queryResourcesByCatalogId(
                catalogId, page, pageSize);
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 综合搜索资源（包含编目和标签信息）
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>支持关键词全文搜索（资源名、文件名、编目、标签）</li>
     *   <li>支持编目ID二次筛选</li>
     *   <li>支持标签ID二次筛选</li>
     *   <li>支持资源库ID列表筛选（libraryIds，可为空）</li>
     *   <li>支持范围参数（range=0表示搜索资源库）</li>
     *   <li>返回结果包含资源关联的标签树（层级结构）</li>
     *   <li>支持分页和排序</li>
     * </ul>
     * 
     * <p><b>返回数据：</b></p>
     * <ul>
     *   <li>items：资源列表（与"我的上传"结构一致）</li>
     *   <li>total：总记录数</li>
     *   <li>page：当前页码</li>
     *   <li>pageSize：每页数量</li>
     *   <li>extData.tags：标签树（层级结构，支持多级，子节点在child字段中）</li>
     *   <li>extData.catalogs：编目列表（含计数）</li>
     * </ul>
     */
    @Deprecated
    @ApiOperation(value = "综合搜索资源", notes = "支持全文搜索、编目/标签筛选、范围参数，返回格式与我的上传一致")
    @GetMapping("/comprehensive-search")
    public ApiResponse<PageResult<AirpResource>> comprehensiveSearchResources(
            @Validated ComprehensiveSearchRequest request) {
        
        try {
            // 调用服务层执行综合搜索
            PageResult<AirpResource> result = airpResourceService.comprehensiveSearchResources(request);
            
            return ApiResponse.success(result, "综合搜索成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "综合搜索失败：" + e.getMessage());
        }
    }

    /**
     * 综合资源搜索（支持编目属性、标签、关键词）
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>支持关键词全文搜索（资源名、文件名）</li>
     *   <li>支持编目筛选（包含编目ID和属性值）</li>
     *   <li>支持标签ID列表筛选</li>
     *   <li>支持资源库ID列表筛选（libraryIds，可为空）</li>
     *   <li>返回结果仅包含资源列表，格式与"我的上传"一致</li>
     *   <li>支持分页和排序</li>
     * </ul>
     * 
     * <p><b>编目筛选说明：</b></p>
     * <ul>
     *   <li>catalogFilters：编目筛选列表，支持多个编目（OR关系）</li>
     *   <li>每个编目可以包含多个属性筛选（AND关系）</li>
     *   <li>每个属性可以包含多个值（OR关系）</li>
     * </ul>
     * 
     * <p><b>标签筛选说明：</b></p>
     * <ul>
     *   <li>tagIds：标签ID列表，多个标签之间是AND关系</li>
     *   <li>即：资源必须同时包含所有指定的标签</li>
     * </ul>
     * 
     * <p><b>返回数据：</b></p>
     * <ul>
     *   <li>items：资源列表（与"我的上传"结构一致）</li>
     *   <li>total：总记录数</li>
     *   <li>page：当前页码</li>
     *   <li>pageSize：每页数量</li>
     * </ul>
     * 
     * @param request 搜索请求
     * @return 分页结果
     */
    @ApiOperation(
        value = "综合资源搜索（支持编目属性）", 
        notes = "支持关键词搜索、编目筛选（含属性）、标签筛选，返回格式与我的上传一致。编目间OR关系，标签间AND关系"
    )
    @PostMapping("/comp-search")
    public ApiResponse<PageResult<AirpResource>> compSearchResources(
            @RequestBody @Validated CompSearchRequest request) {
        
        try {
            // 调用服务层执行综合搜索
            PageResult<AirpResource> result = airpResourceService.compSearchResources(request);
            
            return ApiResponse.success(result, "搜索成功");
        } catch (Exception e) {
            log.error("综合资源搜索失败：{}", e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "搜索失败：" + e.getMessage());
        }
    }

    /**
     * 检查已上传的分片（断点续传）
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>根据文件名和文件大小生成唯一标识</li>
     *   <li>检查临时目录中已上传的分片文件</li>
     *   <li>返回已上传的分片索引列表，前端可以跳过这些分片</li>
     * </ul>
     * 
     * @param request 检查请求（包含文件名和文件大小）
     * @return 已上传的分片索引列表
     */
    @ApiOperation(value = "检查已上传的分片", notes = "断点续传：检查已上传的分片，返回已上传的分片索引列表")
    @PostMapping("/upload/check")
    public ApiResponse<UploadCheckResponse> checkUploadedChunks(@RequestBody @Valid UploadCheckRequest request) {
        try {
            log.info("检查文件: {}, 大小: {}", request.getFileName(), request.getFileSize());

            // 生成文件唯一标识（使用文件名和文件大小）
            String fileHash = getFileHash(request.getFileName(), request.getFileSize());

            // 确保临时目录存在
            File tempDir = new File(tempPath, "resumable-upload");
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }

            File fileTempDir = new File(tempDir, fileHash);
            if (!fileTempDir.exists()) {
                log.info("文件不存在，需要重新上传");
                return ApiResponse.success(new UploadCheckResponse(new ArrayList<>()), "文件不存在，需要重新上传");
            }

            // 扫描已上传的分片
            Set<Integer> uploadedChunks = new HashSet<>();
            File[] chunkFiles = fileTempDir.listFiles((dir, name) -> name.endsWith(".chunk"));
            if (chunkFiles != null) {
                for (File chunkFile : chunkFiles) {
                    try {
                        // 从文件名中提取分片索引
                        String fileName = chunkFile.getName();
                        int dotIndex = fileName.lastIndexOf('.');
                        if (dotIndex > 0) {
                            String indexStr = fileName.substring(0, dotIndex);
                            int index = Integer.parseInt(indexStr);
                            uploadedChunks.add(index);
                        }
                    } catch (NumberFormatException e) {
                        log.error("解析分片文件名失败: {}", chunkFile.getName(), e);
                    }
                }
            }

            log.info("已上传分片数量: {}", uploadedChunks.size());
            return ApiResponse.success(new UploadCheckResponse(new ArrayList<>(uploadedChunks)), "查询成功");
        } catch (Exception e) {
            log.error("检查已上传分片失败: {}", e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "检查失败：" + e.getMessage());
        }
    }

    /**
     * 上传单个分片（断点续传）
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>接收单个分片文件并保存到临时目录</li>
     *   <li>分片文件命名格式：{chunkIndex}.chunk</li>
     *   <li>更新上传状态跟踪</li>
     * </ul>
     * 
     * @param file 分片文件
     * @param fileName 完整文件名
     * @param fileSize 完整文件大小
     * @param chunkIndex 分片索引（从0开始）
     * @param chunkCount 总分片数量
     * @return 上传结果
     */
    @LogRecord(value = "上传分片（断点续传）", logParams = true, logResult = true)
    @ApiOperation(value = "上传单个分片", notes = "断点续传：上传单个分片文件，保存到临时目录")
    @PostMapping("/upload/chunk")
    public ApiResponse<String> uploadChunk(
            @RequestParam("file") @NotNull(message = "文件不能为空") MultipartFile file,
            @RequestParam("fileName") @NotNull(message = "文件名不能为空") String fileName,
            @RequestParam("fileSize") @NotNull(message = "文件大小不能为空") Long fileSize,
            @RequestParam("chunkIndex") @NotNull(message = "分片索引不能为空") Integer chunkIndex,
            @RequestParam("chunkCount") @NotNull(message = "分片数量不能为空") Integer chunkCount) {

        try {
            log.info("上传分片: {}/{} 文件名: {}", chunkIndex, chunkCount, fileName);

            // 生成文件唯一标识
            String fileHash = getFileHash(fileName, fileSize);

            // 确保临时目录存在
            File tempDir = new File(tempPath, "resumable-upload");
            if (!tempDir.exists()) {
                tempDir.mkdirs();
            }

            File fileTempDir = new File(tempDir, fileHash);
            if (!fileTempDir.exists() && !fileTempDir.mkdirs()) {
                throw new IOException("无法创建临时目录");
            }

            // 保存分片
            File chunkFile = new File(fileTempDir, chunkIndex + ".chunk");
            file.transferTo(chunkFile);

            // 更新上传状态
            fileUploadStatus.computeIfAbsent(fileHash, k -> ConcurrentHashMap.newKeySet()).add(chunkIndex);

            log.info("分片 {} 上传成功", chunkIndex);
            return ApiResponse.success("分片上传成功");
        } catch (Exception e) {
            log.error("分片上传失败: {}", e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "分片上传失败：" + e.getMessage());
        }
    }

    /**
     * 合并分片并创建资源记录（断点续传）
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>将所有分片合并为完整文件</li>
     *   <li>将合并后的文件上传到存储服务</li>
     *   <li>创建资源记录并保存到数据库</li>
     *   <li>清理临时分片文件</li>
     * </ul>
     * 
     * @param request 合并请求（包含文件名、分片数量、资源库ID等）
     * @return 资源信息（包含resourceId等）
     */
    @LogRecord(value = "合并分片并创建资源（断点续传）", logParams = true, logResult = true, slowThreshold = 10000L)
    @ApiOperation(value = "合并分片并创建资源", notes = "断点续传：合并所有分片，上传到存储服务，创建资源记录")
    @PostMapping("/upload/merge")
    public ApiResponse<Map<String, Object>> mergeChunks(@RequestBody @Valid MergeRequest request) {
        File tempMergedFile = null;
        try {
            String fileName = request.getFileName();
            Integer chunkCount = request.getChunkCount();
            Long libraryId = request.getLibraryId();
            Long folderId = request.getFolderId();

            Long fileSize = request.getFileSize();
            log.info("合并文件: {}, 分片数量: {}, 资源库ID: {}, 文件大小: {}", fileName, chunkCount, libraryId, fileSize);

            // 生成文件唯一标识（使用文件名和文件大小）
            String fileHash = getFileHash(fileName, fileSize);
            File tempDir = new File(tempPath, "resumable-upload");
            File fileTempDir = new File(tempDir, fileHash);

            // 检查所有分片是否都已上传
            if (!fileTempDir.exists()) {
                return ApiResponse.error(ResponseCode.BUSINESS_ERROR, "没有找到分片文件");
            }

            // 验证所有分片是否存在
            for (int i = 0; i < chunkCount; i++) {
                File chunkFile = new File(fileTempDir, i + ".chunk");
                if (!chunkFile.exists()) {
                    return ApiResponse.error(ResponseCode.BUSINESS_ERROR, "分片文件 " + i + " 不存在");
                }
            }

            // 创建临时合并文件
            tempMergedFile = File.createTempFile("merged_", "_" + fileName.replaceAll("[^a-zA-Z0-9._\\-]", "_"), tempDir);
            
            // 合并文件
            try (FileOutputStream outputStream = new FileOutputStream(tempMergedFile)) {
                for (int i = 0; i < chunkCount; i++) {
                    File chunkFile = new File(fileTempDir, i + ".chunk");
                    try (FileInputStream inputStream = new FileInputStream(chunkFile)) {
                        byte[] buffer = new byte[8192];
                        int length;
                        while ((length = inputStream.read(buffer)) > 0) {
                            outputStream.write(buffer, 0, length);
                        }
                    }
                    // 合并后删除分片文件
                    chunkFile.delete();
                }
            }

            // 获取实际文件大小
            long actualFileSize = tempMergedFile.length();
            log.info("文件合并成功，实际大小: {} 字节", actualFileSize);

            // 获取文件扩展名和Content-Type
            String fileExtension = getFileExtension(fileName);
            String contentType = getContentType(fileExtension);
            
            // 创建 MultipartFile 包装类
            File finalTempMergedFile = tempMergedFile;
            MultipartFile multipartFile = new MultipartFile() {
                @Override
                public String getName() {
                    return "file";
                }

                @Override
                public String getOriginalFilename() {
                    return fileName;
                }

                @Override
                public String getContentType() {
                    return contentType;
                }

                @Override
                public boolean isEmpty() {
                    return actualFileSize == 0;
                }

                @Override
                public long getSize() {
                    return actualFileSize;
                }

                @Override
                public byte[] getBytes() throws IOException {
                    return Files.readAllBytes(finalTempMergedFile.toPath());
                }

                @Override
                public InputStream getInputStream() throws IOException {
                    return new FileInputStream(finalTempMergedFile);
                }

                @Override
                public void transferTo(File dest) throws IOException, IllegalStateException {
                    Files.copy(finalTempMergedFile.toPath(), dest.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                }
            };

            // 使用现有的上传服务创建资源记录
            AirpResource resource = airpResourceService.uploadFile(multipartFile, libraryId, folderId);

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("resourceId", resource.getResourceId());
            result.put("fileName", resource.getResourceName());
            result.put("fileSize", resource.getFileSize());
            result.put("filePath", resource.getFilePath());
            result.put("resourceLibraryId", resource.getResourceLibraryId());
            result.put("folderId", resource.getFolderId());

            // 删除临时目录
            deleteDirectory(fileTempDir);

            // 清除上传状态
            fileUploadStatus.remove(fileHash);

            // 注意：临时合并文件在 finally 块中删除，不在 uploadFile 之前删除
            // 因为 uploadFile 可能会多次读取文件流

            log.info("文件 {} 合并并创建资源成功，资源ID: {}", fileName, resource.getResourceId());
            return ApiResponse.success(result, "文件合并成功");
        } catch (IOException e) {
            log.error("文件合并失败: {}", e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "文件合并失败：" + e.getMessage());
        } catch (Exception e) {
            log.error("合并操作异常: {}", e.getMessage(), e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "合并操作异常：" + e.getMessage());
        } finally {
            // 清理临时合并文件
            if (tempMergedFile != null && tempMergedFile.exists()) {
                try {
                    tempMergedFile.delete();
                } catch (Exception e) {
                    log.warn("清理临时合并文件失败: {}", e.getMessage());
                }
            }
        }
    }

    /**
     * 生成文件哈希（用于标识文件）
     * 
     * @param fileName 文件名
     * @param fileSize 文件大小
     * @return 文件哈希值
     */
    private String getFileHash(String fileName, Long fileSize) {
        try {
            // 使用文件名和文件大小生成MD5哈希
            String input = fileName + "_" + fileSize;
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            log.warn("生成文件哈希失败，使用文件名作为标识: {}", e.getMessage());
            // 如果MD5生成失败，使用文件名和大小作为标识（简化处理）
            return (fileName + "_" + fileSize).replaceAll("[^a-zA-Z0-9_\\-]", "_");
        }
    }

    /**
     * 获取文件扩展名
     * 
     * @param fileName 文件名
     * @return 文件扩展名（不含点号）
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            return fileName.substring(lastDotIndex + 1).toLowerCase();
        }
        return "";
    }

    /**
     * 递归删除目录
     * 
     * @param directory 要删除的目录
     */
    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }
} 