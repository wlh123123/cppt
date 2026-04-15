package com.airp.controller.evaluate;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.exception.BusinessException;
import com.airp.model.dto.request.evaluate.CategoryCreateRequest;
import com.airp.model.dto.request.evaluate.CategoryDeleteRequest;
import com.airp.model.dto.request.evaluate.CategoryUpdateRequest;
import com.airp.model.dto.response.evaluate.CategoryIdResponseVO;
import com.airp.model.dto.response.evaluate.CategoryVO;
import com.airp.service.biz.evaluate.AirpHomeworkCategoryServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * AirpHomeworkCategoryController
 *
 * <p>作业分组管理：获取分组数据、创建分组、修改分组、删除分组等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/26
 */
@Api(tags = "作业分组管理")
@RestController
@RequestMapping("/api/evaluate/homeworks/categories")
public class AirpHomeworkCategoryController {

    @Autowired
    private AirpHomeworkCategoryServiceImpl categoryService;

    /**
     * 获取分组数据
     *
     * @return 分组列表
     */
    @ApiOperation("获取分组数据")
    @GetMapping
    public ApiResponse<List<CategoryVO>> list() {
        try {
            List<CategoryVO> result = categoryService.getList();
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取分组数据失败：" + e.getMessage());
        }
    }

    /**
     * 创建分组
     *
     * @param request 创建请求
     * @return 分组ID
     */
    @ApiOperation("创建分组")
    @PostMapping
    public ApiResponse<CategoryIdResponseVO> create(@RequestBody @Valid CategoryCreateRequest request) {
        try {
            Long categoryId = categoryService.createCategory(request);
            return ApiResponse.success(new CategoryIdResponseVO(categoryId));
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建分组失败：" + e.getMessage());
        }
    }

    /**
     * 修改分组
     *
     * @param categoryId 分组ID
     * @param request 修改请求
     * @return 操作结果
     */
    @ApiOperation("修改分组")
    @PutMapping("/{categoryId}")
    public ApiResponse<Void> update(
            @ApiParam("分组ID") @PathVariable Long categoryId,
            @RequestBody @Valid CategoryUpdateRequest request) {
        try {
            categoryService.updateCategory(categoryId, request);
            return ApiResponse.success(null, "修改分组成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改分组失败：" + e.getMessage());
        }
    }

    /**
     * 删除分组（批量）
     *
     * @param request 删除请求体，包含分组ID数组
     * @return 操作结果
     */
    @ApiOperation("删除分组（批量）")
    @DeleteMapping
    public ApiResponse<Void> delete(@RequestBody @Valid CategoryDeleteRequest request) {
        try {
            categoryService.deleteCategories(request);
            return ApiResponse.success(null, "删除分组成功");
        } catch (BusinessException e) {
            return ApiResponse.error(e.getResponseCode(), e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除分组失败：" + e.getMessage());
        }
    }
}

