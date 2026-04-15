package com.airp.controller.resource;

import com.airp.common.core.domain.ApiResponse;
import com.airp.model.dto.request.resource.BatchCatalogOperationRequest;
import com.airp.model.dto.request.resource.BatchResourceCatalogRequest;
import com.airp.model.dto.request.resource.ResourceCatalogRequest;
import com.airp.model.dto.response.resource.ResourceCatalogVO;
import com.airp.service.biz.resource.AirpResourceCatalogServiceImpl;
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
 * AirpResourceCatalogController
 * 
 * <p>资源编目关联：资源与编目关系的增删改查及批量操作。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "资源编目关联管理")
@RestController
@RequestMapping("/api/resource")
@Validated
public class AirpResourceCatalogController {

    private static final Logger logger = LoggerFactory.getLogger(AirpResourceCatalogController.class);

    @Autowired
    private AirpResourceCatalogServiceImpl resourceCatalogService;

    /**
     * 获取资源关联的所有编目信息
     * 用于资源详情右侧编目区域的数据加载
     * 
     * @param resourceId 资源ID
     * @return 编目信息列表
     */
    @GetMapping("/{resourceId}/catalogs")
    @ApiOperation("获取资源关联的所有编目信息")
    public ApiResponse<List<ResourceCatalogVO>> getResourceCatalogs(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId) {
        
        logger.info("获取资源编目信息, resourceId: {}", resourceId);
        
        try {
            List<ResourceCatalogVO> catalogs = resourceCatalogService.getResourceCatalogs(resourceId);
            return ApiResponse.success(catalogs, "获取成功");
        } catch (Exception e) {
            logger.error("获取资源编目信息失败", e);
            return ApiResponse.error(500, "获取编目信息失败: " + e.getMessage());
        }
    }

    /**
     * 为资源添加编目及其属性值
     * 支持动态编目表单提交
     * 
     * @param resourceId 资源ID
     * @param request 编目添加请求
     * @return 操作结果
     */
    @PostMapping("/{resourceId}/catalog")
    @ApiOperation("为资源添加编目及其属性值")
    public ApiResponse<Void> addResourceCatalog(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @RequestBody @Valid ResourceCatalogRequest request) {
        
        logger.info("添加资源编目, resourceId: {}, request: {}", resourceId, request);
        
        try {
            // 验证资源ID
            if (resourceId == null) {
                logger.error("资源ID为空");
                return ApiResponse.error(400, "资源ID不能为空");
            }
            
            // 设置资源ID
            request.setResourceId(resourceId);
            
            boolean success = resourceCatalogService.addResourceCatalog(request);
            if (success) {
                return ApiResponse.success("添加编目成功");
            } else {
                return ApiResponse.error(400, "添加编目失败，可能编目已存在");
            }
        } catch (Exception e) {
            logger.error("添加资源编目失败", e);
            return ApiResponse.error(500, "添加编目失败: " + e.getMessage());
        }
    }

    /**
     * 编辑资源编目的属性值
     * 支持修改编目卡片中的属性值
     * 
     * @param resourceId 资源ID
     * @param relationId 关联ID
     * @param request 编目编辑请求
     * @return 操作结果
     */
    @PutMapping("/{resourceId}/catalog/{relationId}")
    @ApiOperation("编辑资源编目的属性值")
    public ApiResponse<Void> editResourceCatalog(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @PathVariable @NotNull(message = "关联ID不能为空") Long relationId,
            @RequestBody @Valid ResourceCatalogRequest request) {
        
        logger.info("编辑资源编目, resourceId: {}, relationId: {}, request: {}", 
            resourceId, relationId, request);
        
        try {
            // 设置必要参数
            request.setResourceId(resourceId);
            request.setRelationId(relationId);
            
            boolean success = resourceCatalogService.editResourceCatalog(request);
            if (success) {
                return ApiResponse.success("编辑编目成功");
            } else {
                return ApiResponse.error(400, "编辑编目失败");
            }
        } catch (Exception e) {
            logger.error("编辑资源编目失败", e);
            return ApiResponse.error(500, "编辑编目失败: " + e.getMessage());
        }
    }

    /**
     * 删除资源编目关联及其所有属性值
     * 支持删除编目卡片
     * 
     * @param resourceId 资源ID
     * @param relationId 关联ID
     * @return 操作结果
     */
    @DeleteMapping("/{resourceId}/catalog/{relationId}")
    @ApiOperation("删除资源编目关联及其所有属性值")
    public ApiResponse<Void> deleteResourceCatalog(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @PathVariable @NotNull(message = "关联ID不能为空") Long relationId) {
        
        logger.info("删除资源编目, resourceId: {}, relationId: {}", resourceId, relationId);
        
        try {
            boolean success = resourceCatalogService.deleteResourceCatalog(relationId);
            if (success) {
                return ApiResponse.success("删除编目成功");
            } else {
                return ApiResponse.error(400, "删除编目失败");
            }
        } catch (Exception e) {
            logger.error("删除资源编目失败", e);
            return ApiResponse.error(500, "删除编目失败: " + e.getMessage());
        }
    }

    /**
     * 获取指定编目关联的详细信息
     * 用于编辑时预填充数据
     * 
     * @param resourceId 资源ID
     * @param relationId 关联ID
     * @return 编目关联详细信息
     */
    @GetMapping("/{resourceId}/catalog/{relationId}")
    @ApiOperation("获取指定编目关联的详细信息")
    public ApiResponse<ResourceCatalogVO> getResourceCatalogDetail(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @PathVariable @NotNull(message = "关联ID不能为空") Long relationId) {
        
        logger.info("获取资源编目详情, resourceId: {}, relationId: {}", resourceId, relationId);
        
        try {
            ResourceCatalogVO catalog = resourceCatalogService.getResourceCatalogDetail(relationId);
            if (catalog != null) {
                return ApiResponse.success(catalog, "获取成功");
            } else {
                return ApiResponse.error(404, "编目信息不存在");
            }
        } catch (Exception e) {
            logger.error("获取资源编目详情失败", e);
            return ApiResponse.error(500, "获取编目详情失败: " + e.getMessage());
        }
    }

    /**
     * 检查资源是否已关联指定编目
     * 用于避免重复添加
     * 
     * @param resourceId 资源ID
     * @param catalogId 编目ID
     * @return 是否已关联
     */
    @GetMapping("/{resourceId}/catalog/{catalogId}/exists")
    @ApiOperation("检查资源是否已关联指定编目")
    public ApiResponse<Boolean> checkResourceCatalogExists(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId,
            @PathVariable @NotNull(message = "编目ID不能为空") Long catalogId) {
        
        logger.info("检查资源编目关联, resourceId: {}, catalogId: {}", resourceId, catalogId);
        
        try {
            boolean exists = resourceCatalogService.isResourceCatalogExists(resourceId, catalogId);
            return ApiResponse.success(exists, "检查完成");
        } catch (Exception e) {
            logger.error("检查资源编目关联失败", e);
            return ApiResponse.error(500, "检查失败: " + e.getMessage());
        }
    }

    /**
     * 获取编目的属性定义
     * 用于动态生成表单
     * 
     * @param catalogId 编目ID
     * @return 编目属性定义列表
     */
    @GetMapping("/catalog/{catalogId}/attributes")
    @ApiOperation("获取编目的属性定义")
    public ApiResponse<List<Object>> getCatalogAttributes(
            @PathVariable @NotNull(message = "编目ID不能为空") Long catalogId) {
        
        logger.info("获取编目属性定义, catalogId: {}", catalogId);
        
        try {
            List<Object> attributes = resourceCatalogService.getCatalogAttributes(catalogId);
            return ApiResponse.success(attributes, "获取成功");
        } catch (Exception e) {
            logger.error("获取编目属性定义失败", e);
            return ApiResponse.error(500, "获取属性定义失败: " + e.getMessage());
        }
    }

    /**
     * 批量删除资源的编目关联
     * 用于删除资源时清理相关数据
     * 
     * @param resourceId 资源ID
     * @return 操作结果
     */
    @DeleteMapping("/{resourceId}/catalogs")
    @ApiOperation("批量删除资源的编目关联")
    public ApiResponse<Void> deleteResourceCatalogs(
            @PathVariable @NotNull(message = "资源ID不能为空") Long resourceId) {
        
        logger.info("批量删除资源编目, resourceId: {}", resourceId);
        
        try {
            boolean success = resourceCatalogService.deleteResourceCatalogsByResourceId(resourceId);
            if (success) {
                return ApiResponse.success("删除成功");
            } else {
                return ApiResponse.error(400, "删除失败");
            }
        } catch (Exception e) {
            logger.error("批量删除资源编目失败", e);
            return ApiResponse.error(500, "删除失败: " + e.getMessage());
        }
    }

    /**
     * 批量编目操作（旧版，单个资源）
     * 用于资源详情页面的批量编目变更提交
     * 支持新增、编辑、删除编目的批量操作
     * 
     * @param request 批量编目操作请求
     * @return 操作结果
     * @deprecated 已废弃，请使用新版批量资源关联编目接口 POST /api/resource/catalog/batch
     */
    @Deprecated
    @PostMapping("/catalog/batch-old")
    @ApiOperation(value = "批量编目操作（旧版）", notes = "已废弃，请使用新版批量资源关联编目接口 POST /api/resource/catalog/batch")
    public ApiResponse<Void> batchCatalogOperation(
            @RequestBody @Valid BatchCatalogOperationRequest request) {
        
        logger.info("批量编目操作（旧版）, request: {}", request);
        
        try {
            // 验证请求参数
            if (request.getResourceId() == null) {
                return ApiResponse.error(400, "资源ID不能为空");
            }
            
            // 检查是否有任何操作
            boolean hasOperations = (request.getAddedCatalogs() != null && !request.getAddedCatalogs().isEmpty()) ||
                                  (request.getEditedCatalogs() != null && !request.getEditedCatalogs().isEmpty()) ||
                                  (request.getDeletedRelationIds() != null && !request.getDeletedRelationIds().isEmpty());
            
            if (!hasOperations) {
                return ApiResponse.error(400, "没有需要执行的操作");
            }
            
            // 执行批量操作
            boolean success = resourceCatalogService.batchCatalogOperation(request);
            
            if (success) {
                return ApiResponse.success("批量编目操作成功");
            } else {
                return ApiResponse.error(400, "批量编目操作失败");
            }
        } catch (Exception e) {
            logger.error("批量编目操作失败", e);
            return ApiResponse.error(500, "批量编目操作失败: " + e.getMessage());
        }
    }

    /**
     * 批量资源关联编目（新版，支持多资源）
     * 支持多个资源同时关联多个编目
     * 
     * <p><b>功能说明：</b></p>
     * <ul>
     *   <li>支持批量资源操作：可以选中多个资源统一设置编目</li>
     *   <li>追加模式（append）：在现有编目基础上增加新编目（去重）</li>
     *   <li>覆盖模式（overwrite）：删除资源的所有编目，重新关联</li>
     * </ul>
     * 
     * <p><b>请求示例：</b></p>
     * <pre>
     * {
     *   "resourceIds": [249, 250, 251],
     *   "catalogs": [
     *     {
     *       "catalogId": 47,
     *       "attributeValues": [
     *         {"attributeId": 116, "attributeValue": ["初中", "高中"]}
     *       ],
     *       "remark": "批量设置编目"
     *     }
     *   ],
     *   "action": "append",
     *   "remark": "批量资源关联编目"
     * }
     * </pre>
     * 
     * @param request 批量资源关联编目请求
     * @return 操作结果
     */
    @PostMapping("/catalog/batch")
    @ApiOperation(value = "批量资源关联编目", notes = "支持多资源批量关联编目，action可选：append追加、overwrite覆盖")
    public ApiResponse<String> batchResourceCatalog(@RequestBody @Valid BatchResourceCatalogRequest request) {
        
        logger.info("批量资源关联编目, request: {}", request);
        
        try {
            int successCount = resourceCatalogService.batchResourceCatalogOperation(request);
            
            String message = String.format("批量关联编目完成：成功处理%d个资源", successCount);
            return ApiResponse.success(message);
        } catch (Exception e) {
            logger.error("批量资源关联编目失败", e);
            return ApiResponse.error(500, "批量资源关联编目失败: " + e.getMessage());
        }
    }
}