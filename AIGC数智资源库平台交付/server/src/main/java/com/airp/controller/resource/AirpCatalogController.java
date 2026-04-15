package com.airp.controller.resource;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.core.domain.PageResponse;
import com.airp.model.dto.request.resource.CreateCatalogRequest;
import com.airp.model.dto.request.resource.UpdateCatalogRequest;
import com.airp.model.dto.response.resource.CatalogVO;
import com.airp.service.biz.resource.AirpCatalogServiceImpl;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * AirpCatalogController
 * 
 * <p>编目管理：提供编目的增删改查与可删除性判断等接口。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "编目管理")
@RestController
@RequestMapping("/api/resource/catalog")
@Validated
public class AirpCatalogController {

    @Autowired
    private AirpCatalogServiceImpl catalogService;

    /**
     * 获取编目列表
     * 
     * <p><b>排序字段说明：</b></p>
     * <ul>
     *   <li>resourceCount - 关联资源数量</li>
     *   <li>catalogName - 编目名称</li>
     *   <li>sortOrder - 排序字段</li>
     *   <li>createTime - 创建时间</li>
     *   <li>updateTime - 更新时间</li>
     * </ul>
     * 
     * <p><b>排序示例：</b></p>
     * <ul>
     *   <li>按资源数量降序：sortField=resourceCount&sortOrder=1</li>
     *   <li>按编目名称升序：sortField=catalogName&sortOrder=0</li>
     * </ul>
     */
    @ApiOperation(value = "获取编目列表", notes = "支持分页、搜索和排序。排序字段：resourceCount资源数量、catalogName编目名称、sortOrder排序、createTime创建时间")
    @GetMapping("/list")
    public PageResponse<CatalogVO> getCatalogList(
            @ApiParam("页码") @RequestParam(defaultValue = "1") @Min(value = 1, message = "页码必须大于0") Integer pageNum,
            @ApiParam("页面大小") @RequestParam(defaultValue = "10") @Min(value = 1, message = "页面大小必须大于0") @Max(value = 100, message = "页面大小不能超过100") Integer pageSize,
            @ApiParam("搜索关键词") @RequestParam(required = false) @Size(max = 100, message = "搜索关键词长度不能超过100个字符") String keyword,
            @ApiParam("排序字段") @RequestParam(required = false) @Size(max = 50, message = "排序字段长度不能超过50个字符") String sortField,
            @ApiParam("排序方向") @RequestParam(required = false) Integer sortOrder) {
        try {
            return catalogService.getCatalogList(pageNum, pageSize, keyword, sortField, sortOrder);
        } catch (Exception e) {
            return PageResponse.error(ResponseCode.INTERNAL_ERROR, pageNum, pageSize);
        }
    }

    /**
     * 根据ID获取编目详情
     */
    @ApiOperation("获取编目详情")
    @GetMapping("/{id}")
    public ApiResponse<CatalogVO> getCatalogById(
            @ApiParam("编目ID") @PathVariable @NotNull(message = "编目ID不能为空") Long id) {
        try {
            CatalogVO catalog = catalogService.getCatalogById(id);
            return ApiResponse.success(catalog);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取编目详情失败：" + e.getMessage());
        }
    }

    /**
     * 创建编目
     */
    @ApiOperation("创建编目")
    @PostMapping
    public ApiResponse<Void> createCatalog(
            @ApiParam("创建编目请求") @RequestBody @Valid CreateCatalogRequest request) {
        try {
            catalogService.createCatalog(request);
            return ApiResponse.success("编目创建成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "创建编目失败：" + e.getMessage());
        }
    }

    /**
     * 更新编目
     */
    @ApiOperation("更新编目")
    @PutMapping("/{id}")
    public ApiResponse<Void> updateCatalog(
            @ApiParam("编目ID") @PathVariable @NotNull(message = "编目ID不能为空") Long id,
            @ApiParam("更新编目请求") @RequestBody @Valid UpdateCatalogRequest request) {
        try {
            catalogService.updateCatalog(id, request);
            return ApiResponse.success("编目更新成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "更新编目失败：" + e.getMessage());
        }
    }

    /**
     * 删除编目
     */
    @ApiOperation("删除编目")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCatalog(
            @ApiParam("编目ID") @PathVariable @NotNull(message = "编目ID不能为空") Long id) {
        try {
            catalogService.deleteCatalog(id);
            return ApiResponse.success("编目删除成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除编目失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除编目
     */
    @ApiOperation("批量删除编目")
    @DeleteMapping("/batch")
    public ApiResponse<Void> batchDeleteCatalog(
            @ApiParam("编目ID列表") @RequestBody @NotEmpty(message = "编目ID列表不能为空") List<Long> ids) {
        try {
            catalogService.batchDeleteCatalog(ids);
            return ApiResponse.success("编目批量删除成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "批量删除编目失败：" + e.getMessage());
        }
    }

    /**
     * 检查编目是否可删除
     */
    @ApiOperation("检查编目是否可删除")
    @GetMapping("/{id}/deletable")
    public ApiResponse<Boolean> checkCatalogDeletable(
            @ApiParam("编目ID") @PathVariable @NotNull(message = "编目ID不能为空") Long id) {
        try {
            boolean deletable = catalogService.checkCatalogDeletable(id);
            return ApiResponse.success(deletable);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "检查编目是否可删除失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有启用的编目列表（用于下拉选择）
     * 用于配置编目
     */
    @ApiOperation("获取所有启用的编目列表")
    @GetMapping("/enabled")
    public ApiResponse<List<CatalogVO>> getAllEnabledCatalogs() {
        try {
            List<CatalogVO> catalogs = catalogService.getAllEnabledCatalogs();
            return ApiResponse.success(catalogs);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取启用编目列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取所有启用的编目列表（属性值如果是文本的话，则要统计所有关联此编目设置过的文本值）
     * 用于综合搜索中的编目列表
     */
    @ApiOperation("获取所有启用和用户关联的编目列表")
    @GetMapping("/uenabled")
    public ApiResponse<List<CatalogVO>> getAllUsersCatalogs() {
        try {
            List<CatalogVO> catalogs = catalogService.getAllUserEnabledCatalogs();
            return ApiResponse.success(catalogs);
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取启用编目列表失败：" + e.getMessage());
        }
    }
}