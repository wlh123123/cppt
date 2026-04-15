package com.airp.controller.course.front;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.PageUtils;
import com.airp.model.dto.request.course.CourseCategoryResourceAddRequest;
import com.airp.model.dto.request.course.CourseCategoryResourceDeleteRequest;
import com.airp.model.dto.request.course.CourseCategoryResourceUpdateRequest;
import com.airp.model.dto.response.PageResult;
import com.airp.model.dto.response.course.CourseCategoryResourceVO;
import com.airp.service.biz.course.AirpCourseCatalogResourceServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
@RequestMapping("/api/course/front/courses/{courseId}/categories/{categoryId}/resources")
public class AirpCourseCatalogResourceFrontController {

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
            List<String> knowledgePoint = request.getKnowledgePoint();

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
}
