package com.airp.controller.resource;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.entity.resource.AirpResourceFavorite;
import com.airp.model.dto.request.resource.FavoriteQueryRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.resource.ResourceFavoriteVO;
import com.airp.service.biz.resource.AirpResourceFavoriteServiceImpl;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;

import javax.validation.constraints.NotNull;

import org.springframework.validation.annotation.Validated;

/**
 * AirpResourceFavoriteController
 * 
 * <p>资源收藏：新增、取消、列表与状态查询等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "资源收藏管理")
@RestController
@RequestMapping("/api/resource/favorite")
@Validated
public class AirpResourceFavoriteController
{
    @Autowired
    private AirpResourceFavoriteServiceImpl resourceFavoriteService;

    /**
     * 查询资源收藏列表（支持排序和分页）。
     * <p>注意：如果是查询当前用户的收藏列表，建议使用 GET /api/resource/favorite/my 接口，它提供了更完善的排序和分页功能。</p>
     * @param query 查询条件（支持分页、排序、过滤）
     * @return 收藏列表（分页结果）
     */
    @ApiOperation(value = "查询资源收藏列表（支持排序）", notes = "注意：如果是查询当前用户的收藏，建议使用 GET /api/resource/favorite/my 接口")
    @GetMapping("/list")
    public ApiResponse<PageResult<AirpResourceFavorite>> list(@Validated FavoriteQueryRequest query)
    {
        try {
            // 构建查询实体（用于过滤条件）
            AirpResourceFavorite resourceFavorite = new AirpResourceFavorite();
            resourceFavorite.setResourceLibraryId(query.getResourceLibraryId());
            resourceFavorite.setFileType(query.getFileType());
            resourceFavorite.setResourceName(query.getKeyword());
            resourceFavorite.setResourceType(query.getResourceType());
            
            // 如果查询当前用户的收藏，使用分页接口（支持排序）
            Long currentUserId = com.airp.common.utils.SecurityUtils.getUserId();
            if (currentUserId != null) {
                resourceFavorite.setCreateBy(String.valueOf(currentUserId));
                // 使用支持排序的分页方法
                List<ResourceFavoriteVO> voList = resourceFavoriteService.getUserFavoritesWithPagination(
                    currentUserId, query.getPage(), query.getPageSize(), 
                    query.getSortField(), query.getSortOrder(),
                    query.getResourceLibraryId(), query.getFileType(), 
                    query.getKeyword(), query.getResourceType()
                );
                
                Long total = resourceFavoriteService.countUserFavorites(
                    currentUserId, query.getResourceLibraryId(), 
                    query.getFileType(), query.getKeyword(), query.getResourceType()
                );
                
                // 转换为实体列表（保持向后兼容）
                List<AirpResourceFavorite> list = voList.stream()
                    .map(vo -> {
                        AirpResourceFavorite favorite = new AirpResourceFavorite();
                        org.springframework.beans.BeanUtils.copyProperties(vo, favorite);
                        return favorite;
                    })
                    .collect(java.util.stream.Collectors.toList());
                
                PageResult<AirpResourceFavorite> result = PageResult.of(
                    list, query.getPage(), query.getPageSize(), total
                );
                
                return ApiResponse.success(result, "查询资源收藏列表成功");
            } else {
                // 未登录或查询所有用户收藏（不支持排序，使用旧方法）
                List<AirpResourceFavorite> list = resourceFavoriteService.selectResourceFavoriteList(resourceFavorite);
                PageResult<AirpResourceFavorite> result = PageResult.of(
                    list, query.getPage(), query.getPageSize(), (long) list.size()
                );
                return ApiResponse.success(result, "查询资源收藏列表成功");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询资源收藏列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取资源收藏详细信息。
     * @param favoriteId 收藏ID
     * @return 收藏详情
     */
    @ApiOperation("获取资源收藏详细信息")
    @GetMapping(value = "/{favoriteId}")
    public ApiResponse<AirpResourceFavorite> getInfo(@ApiParam("收藏ID") @PathVariable("favoriteId") @NotNull(message = "收藏ID不能为空") Long favoriteId)
    {
        try {
            AirpResourceFavorite resourceFavorite = resourceFavoriteService.selectResourceFavoriteByFavoriteId(favoriteId);
            if (resourceFavorite == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "收藏记录不存在");
            }
            return ApiResponse.success(resourceFavorite, "获取资源收藏详细信息成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取资源收藏详细信息失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除资源收藏。
     * @param favoriteIds 收藏ID数组
     * @return 操作结果
     */
    @ApiOperation("删除资源收藏")
    @DeleteMapping("/{favoriteIds}")
    public ApiResponse<Void> remove(@ApiParam("收藏ID数组") @PathVariable @NotNull(message = "收藏ID不能为空") Long[] favoriteIds)
    {
        try {
            int result = resourceFavoriteService.deleteResourceFavoriteByFavoriteIds(favoriteIds);
            return result > 0 ? ApiResponse.success("删除资源收藏成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除资源收藏失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除资源收藏失败：" + e.getMessage());
        }
    }

    /**
     * 添加收藏。
     * @param request 请求体，包含 resourceId/resourceType/resourceName/resourcePath 等
     * @return 操作结果
     */
    @ApiOperation("添加收藏")
    @PostMapping("/add")
    public ApiResponse<Void> addFavorite(@RequestBody Map<String, Object> request)
    {
        try {
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            Long resourceId = Long.valueOf(request.get("resourceId").toString());
            String resourceType = request.get("resourceType").toString();
            String resourceName = request.get("resourceName").toString();
            String resourcePath = request.get("resourcePath").toString();
            Long resourceLibraryId = Long.valueOf(request.get("resourceLibraryId").toString());
            String resourceLibraryName = request.get("resourceLibraryName").toString();
            String fileType = request.get("fileType") != null ? request.get("fileType").toString() : null;
            Long fileSize = request.get("fileSize") != null ? Long.valueOf(request.get("fileSize").toString()) : null;
            
            int result = resourceFavoriteService.addFavorite(
                userId, resourceId, resourceType, resourceName,
                resourcePath, resourceLibraryId, resourceLibraryName,
                fileType, fileSize
            );
            
            if (result > 0) {
                return ApiResponse.success("收藏成功");
            } else if (result == 0) {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "该资源已收藏");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "收藏失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "收藏失败：" + e.getMessage());
        }
    }

    /**
     * 取消收藏。
     * @param request 请求体，包含 resourceId/resourceType
     * @return 操作结果
     */
    @ApiOperation("取消收藏")
    @PostMapping("/cancel")
    public ApiResponse<Void> cancelFavorite(@RequestBody Map<String, Object> request)
    {
        try {
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            Long resourceId = Long.valueOf(request.get("resourceId").toString());
            String resourceType = request.get("resourceType").toString();
            
            int result = resourceFavoriteService.cancelFavorite(userId, resourceId, resourceType);
            
            if (result > 0) {
                return ApiResponse.success("取消收藏成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "取消收藏失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "取消收藏失败：" + e.getMessage());
        }
    }

    /**
     * 批量取消收藏。
     * @param favoriteIds 收藏ID数组
     * @return 操作结果
     */
    @ApiOperation("批量取消收藏")
    @PostMapping("/batchCancel")
    public ApiResponse<Void> batchCancelFavorite(@RequestBody Long[] favoriteIds)
    {
        try {
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            int result = resourceFavoriteService.batchCancelFavorite(userId, favoriteIds);
            
            if (result > 0) {
                return ApiResponse.success("批量取消收藏成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量取消收藏失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量取消收藏失败：" + e.getMessage());
        }
    }

    /**
     * 获取我的收藏列表（分页）。
     * @param query 查询条件（支持分页、排序、过滤）
     * @return 我的收藏列表（分页）
     */
    @ApiOperation(value = "获取我的收藏列表（分页）", notes = "支持分页、排序、过滤条件。可按照资源名称、文件大小、收藏时间、文件类型排序。")
    @GetMapping("/my")
    public ApiResponse<PageResult<ResourceFavoriteVO>> getMyFavorites(@Validated FavoriteQueryRequest query)
    {
        try {
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            if (userId == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "未获取到用户信息");
            }
            
            // 查询收藏列表
            List<ResourceFavoriteVO> list = resourceFavoriteService.getUserFavoritesWithPagination(
                userId, query.getPage(), query.getPageSize(), query.getSortField(), query.getSortOrder(),
                query.getResourceLibraryId(), query.getFileType(), query.getKeyword(), query.getResourceType()
            );
            
            // 查询总数
            Long total = resourceFavoriteService.countUserFavorites(
                userId, query.getResourceLibraryId(), query.getFileType(), query.getKeyword(), query.getResourceType()
            );
            
            // 构建分页结果
            PageResult<ResourceFavoriteVO> result = PageResult.of(
                list, query.getPage(), query.getPageSize(), total
            );
            
            return ApiResponse.success(result, "获取我的收藏列表成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取我的收藏列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取我的收藏列表（不分页，兼容旧接口）。
     * @return 我的收藏列表
     * @deprecated 已废弃，请使用分页接口 GET /api/resource/favorite/my
     */
    @Deprecated
    @ApiOperation(value = "获取我的收藏列表（不分页）", notes = "⚠️已废弃，请使用分页接口 GET /api/resource/favorite/my")
    @GetMapping("/my/all")
    public ApiResponse<List<AirpResourceFavorite>> getMyFavoritesAll()
    {
        try {
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            List<AirpResourceFavorite> list = resourceFavoriteService.getUserFavorites(userId);
            return ApiResponse.success(list, "获取我的收藏列表成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取我的收藏列表失败：" + e.getMessage());
        }
    }

    /**
     * 检查是否已收藏。
     * @param resourceId 资源ID
     * @param resourceType 资源类型
     * @return 是否已收藏
     */
    @ApiOperation("检查是否已收藏")
    @GetMapping("/check")
    public ApiResponse<Boolean> checkFavorite(@RequestParam @NotNull(message = "资源ID不能为空") Long resourceId, @RequestParam @NotNull(message = "资源类型不能为空") String resourceType)
    {
        try {
            Long userId = com.airp.common.utils.SecurityUtils.getUserId();
            boolean isFavorite = resourceFavoriteService.isUserFavorite(userId, resourceId, resourceType);
            return ApiResponse.success(isFavorite, "检查收藏状态成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "检查收藏状态失败：" + e.getMessage());
        }
    }
} 