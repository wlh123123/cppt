package com.airp.controller.course;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.service.biz.course.AirpCourseCatalogResourceServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.airp.model.dto.response.course.CourseCategoryResourceVO;
import com.airp.model.dto.response.PageResult;
import com.airp.common.utils.PageUtils;
import com.airp.model.dto.request.course.CourseCategoryResourceAddRequest;
import com.airp.model.dto.request.course.CourseCategoryResourceUpdateRequest;
import com.airp.model.dto.request.course.CourseCategoryResourceDeleteRequest;
import com.airp.model.dto.request.course.CourseCategoryResourceSortRequest;

/**
 * AirpCourseCatalogResourceController
 *
 * <p>课程目录资源管理接口</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/29
 */
@Api(tags = "课程目录资源管理")
@RestController
@RequestMapping("/api/course/courses/{courseId}/categories/{categoryId}/resources")
public class AirpCourseCatalogResourceController {

    @Autowired
    private AirpCourseCatalogResourceServiceImpl resourceService;

    /**
     * 查询目录下的资源列表
     */
    @ApiOperation("查询目录下的资源列表")
    @GetMapping
    public ApiResponse<PageResult<CourseCategoryResourceVO>> list(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @ApiParam("页码") @RequestParam(required = false, defaultValue = "1") Integer page,
            @ApiParam("每页大小") @RequestParam(required = false, defaultValue = "20") Integer size) {
        try {
            // 使用统一的分页工具类
            PageResult<CourseCategoryResourceVO> result = PageUtils.pageQuery(
                    page,
                    size,
                    (v) -> resourceService.listResourcesRaw(categoryId),
                    (row) -> resourceService.convertToVO(row)
            );
            return ApiResponse.success(result, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败：" + e.getMessage());
        }
    }

    /**
     * 添加目录资源
     */
    @ApiOperation("添加目录资源")
    @PostMapping
    public ApiResponse<Void> add(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryResourceAddRequest request) {
        try {
            List<Long> resourceIds = request.getResourceIds();
            if (resourceIds == null || resourceIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "资源ID列表不能为空");
            }

            boolean success = resourceService.addResources(categoryId, resourceIds);
            if (success) {
                return ApiResponse.success(null, "添加资源成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "添加资源失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "添加失败：" + e.getMessage());
        }
    }

    /**
     * 修改目录资源设置
     * 
     * <p>支持修改：</p>
     * <ul>
     *   <li>是否必学（isRequired）：0-否，1-是</li>
     *   <li>关联知识点（knowledgePoint）：字符串数组，空数组表示清空知识点</li>
     * </ul>
     * <p>至少需要提供一个要修改的字段</p>
     */
    @ApiOperation("修改目录资源设置")
    @PutMapping("/{resourceId}")
    public ApiResponse<Void> update(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @ApiParam("资源ID") @PathVariable Long resourceId,
            @RequestBody CourseCategoryResourceUpdateRequest request) {
        try {
            Integer isRequired = request.getIsRequired();
            java.util.List<String> knowledgePoint = request.getKnowledgePoint();

            // 验证：至少需要提供一个要修改的字段
            if (isRequired == null && knowledgePoint == null) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "至少需要提供一个要修改的字段（isRequired 或 knowledgePoint）");
            }

            boolean success = resourceService.updateRequired(categoryId, resourceId, isRequired, knowledgePoint);
            if (success) {
                return ApiResponse.success(null, "修改资源设置成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改资源设置失败，资源不存在");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改失败：" + e.getMessage());
        }
    }

    /**
     * 删除目录资源
     */
    @ApiOperation("删除目录资源")
    @DeleteMapping
    public ApiResponse<Void> remove(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryResourceDeleteRequest request) {
        try {
            List<Long> resourceIds = request.getResourceIds();
            if (resourceIds == null || resourceIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "资源ID列表不能为空");
            }

            boolean success = resourceService.removeResources(categoryId, resourceIds);
            if (success) {
                return ApiResponse.success(null, "删除资源成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除资源失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除失败：" + e.getMessage());
        }
    }

    /**
     * 更新目录资源排序
     * 
     * <p>根据传入的关联ID列表顺序，更新资源的排序值。</p>
     * <p>关联ID列表的顺序即为新的排序顺序（索引0对应sort_order=0，索引1对应sort_order=1，以此类推）。</p>
     */
    @ApiOperation("更新目录资源排序")
    @PutMapping("/sort")
    public ApiResponse<Void> sort(
            @ApiParam("课程ID") @PathVariable Long courseId,
            @ApiParam("目录ID") @PathVariable Long categoryId,
            @RequestBody CourseCategoryResourceSortRequest request) {
        try {
            List<Long> relationIds = request.getRelationIds();
            if (relationIds == null || relationIds.isEmpty()) {
                return ApiResponse.error(ResponseCode.PARAM_ERROR, "关联ID列表不能为空");
            }

            boolean success = resourceService.updateSortOrder(categoryId, relationIds);
            if (success) {
                return ApiResponse.success(null, "排序更新成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "排序更新失败，请检查关联ID是否都属于该目录");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "排序更新失败：" + e.getMessage());
        }
    }
}
