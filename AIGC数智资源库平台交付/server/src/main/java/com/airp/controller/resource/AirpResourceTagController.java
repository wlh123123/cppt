package com.airp.controller.resource;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.resource.ResourceTagRequest;
import com.airp.model.dto.request.resource.BatchResourceTagRequest;
import com.airp.model.dto.response.resource.ResourceTagVO;
import com.airp.service.biz.resource.AirpResourceTagServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * AirpResourceTagController
 * 
 * <p>资源标签关联：资源与标签关系的查询、批量操作、增删与存在性检查。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "资源标签关联管理")
@RestController
@RequestMapping("/api/resource")
@Validated
public class AirpResourceTagController {

    private static final Logger logger = LoggerFactory.getLogger(AirpResourceTagController.class);

    @Autowired
    private AirpResourceTagServiceImpl resourceTagService;

    /**
     * 获取资源关联的所有标签信息
     * 用于资源详情右侧标签区域的数据加载
     * 
     * @param resourceId 资源ID
     * @return 标签信息列表
     */
    @GetMapping("/{resourceId}/tags")
    @ApiOperation("获取资源关联的所有标签信息")
    public ApiResponse<List<ResourceTagVO>> getResourceTags(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId) {
        
        logger.info("获取资源标签信息, resourceId: {}", resourceId);
        
        try {
            List<ResourceTagVO> tags = resourceTagService.getResourceTags(resourceId);
            return ApiResponse.success(tags, "获取成功");
        } catch (Exception e) {
            logger.error("获取资源标签信息失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取资源标签信息失败: " + e.getMessage());
        }
    }

    /**
     * 批量操作资源标签关联（旧版，单个资源）
     * 支持添加和删除标签关联，在资源详情保存时调用
     * 
     * @param request 操作请求
     * @return 操作结果
     * @deprecated 已废弃，请使用新版批量资源关联标签接口 POST /api/resource/tags/batch
     */
    @Deprecated
    @PostMapping("/tags/batch-old")
    @ApiOperation(value = "批量操作资源标签关联（旧版）", notes = "⚠️已废弃，请使用新版批量资源关联标签接口 POST /api/resource/tags/batch")
    public ApiResponse<Boolean> batchOperateResourceTags(
            @Valid @RequestBody ResourceTagRequest request) {
        
        logger.info("批量操作资源标签关联（旧版）, request: {}", request);
        
        try {
            boolean success = resourceTagService.batchOperateResourceTags(request);
            return ApiResponse.success(success, "操作成功");
        } catch (Exception e) {
            logger.error("批量操作资源标签关联失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "操作失败: " + e.getMessage());
        }
    }

    /**
     * 批量资源关联标签（新版，支持多资源）
     * 支持多个资源同时关联多个标签
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>支持批量资源操作：可以选中多个资源统一设置标签</li>
     *   <li>追加模式（append）：在现有标签基础上增加新标签（去重）</li>
     *   <li>覆盖模式（overwrite）：删除资源的所有标签，重新关联</li>
     * </ul>
     * 
     * <p><b>请求示例：</b></p>
     * <pre>
     * {
     *   "resourceIds": [249, 250, 251],
     *   "tagIds": [71, 72, 73],
     *   "action": "append",
     *   "remark": "批量资源关联标签"
     * }
     * </pre>
     * 
     * @param request 批量资源关联标签请求
     * @return 操作结果
     */
    @PostMapping("/tags/batch")
    @ApiOperation(value = "批量资源关联标签", notes = "支持多资源批量关联标签，action可选：append追加、overwrite覆盖")
    public ApiResponse<String> batchResourceTags(
            @Valid @RequestBody BatchResourceTagRequest request) {
        
        logger.info("批量资源关联标签, request: {}", request);
        
        try {
            int successCount = resourceTagService.batchResourceTagOperation(request);
            
            String message = String.format("批量关联标签完成：成功处理%d个资源", successCount);
            return ApiResponse.success(message);
        } catch (Exception e) {
            logger.error("批量资源关联标签失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量资源关联标签失败: " + e.getMessage());
        }
    }

    /**
     * 添加资源标签关联
     * 
     * @param resourceId 资源ID
     * @param tagIds 标签ID列表
     * @param createBy 创建者
     * @return 操作结果
     */
    @PostMapping("/{resourceId}/tags")
    @ApiOperation("添加资源标签关联")
    public ApiResponse<Boolean> addResourceTags(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @RequestParam @NotNull(message = "标签ID列表不能为空") List<Long> tagIds,
            @RequestParam(defaultValue = "system") String createBy) {
        
        logger.info("添加资源标签关联, resourceId: {}, tagIds: {}", resourceId, tagIds);
        
        try {
            boolean success = resourceTagService.addResourceTags(resourceId, tagIds);
            return ApiResponse.success(success, "添加成功");
        } catch (Exception e) {
            logger.error("添加资源标签关联失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "添加失败: " + e.getMessage());
        }
    }

    /**
     * 删除资源标签关联
     * 
     * @param relationIds 关联ID列表
     * @param updateBy 更新者
     * @return 操作结果
     */
    @DeleteMapping("/tags")
    @ApiOperation("删除资源标签关联")
    public ApiResponse<Boolean> deleteResourceTags(
            @RequestParam @NotNull(message = "关联ID列表不能为空") List<Long> relationIds,
            @RequestParam(defaultValue = "system") String updateBy) {
        
        logger.info("删除资源标签关联, relationIds: {}", relationIds);
        
        try {
            boolean success = resourceTagService.deleteResourceTags(relationIds, updateBy);
            return ApiResponse.success(success, "删除成功");
        } catch (Exception e) {
            logger.error("删除资源标签关联失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败: " + e.getMessage());
        }
    }

    /**
     * 检查资源标签关联是否存在
     * 
     * @param resourceId 资源ID
     * @param tagId 标签ID
     * @return 是否存在
     */
    @GetMapping("/{resourceId}/tags/exists")
    @ApiOperation("检查资源标签关联是否存在")
    public ApiResponse<Boolean> existsResourceTagRelation(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @RequestParam @NotNull(message = "标签ID不能为空") Long tagId) {
        
        logger.info("检查资源标签关联是否存在, resourceId: {}, tagId: {}", resourceId, tagId);
        
        try {
            boolean exists = resourceTagService.existsResourceTagRelation(resourceId, tagId);
            return ApiResponse.success(exists, "检查完成");
        } catch (Exception e) {
            logger.error("检查资源标签关联是否存在失败", e);
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "检查失败: " + e.getMessage());
        }
    }
}