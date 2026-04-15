package com.airp.controller.resource;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.model.entity.resource.AirpResourceLibrary;
import com.airp.model.dto.response.resource.ResourceLibraryVO;
import com.airp.service.biz.resource.AirpResourceLibraryServiceImpl;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import javax.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;

/**
 * AirpResourceLibraryController
 * 
 * <p>资源库类型：资源库类型的增删改查与详情获取。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "资源库管理")
@RestController
@RequestMapping("/api/resource/library")
@Validated
public class AirpResourceLibraryController
{
    @Autowired
    private AirpResourceLibraryServiceImpl airpResourceLibraryService;

    /**
     * 查询资源库类型列表（不分页）。
     * @param airpResourceLibrary 查询条件
     * @return 资源库列表
     */
    @ApiOperation("查询资源库类型列表")
    @GetMapping("/list")
    public ApiResponse<List<ResourceLibraryVO>> list(AirpResourceLibrary airpResourceLibrary)
    {
        try {
            List<ResourceLibraryVO> list = airpResourceLibraryService.selectAirpResourceLibraryList(airpResourceLibrary);
            return ApiResponse.success(list, "查询资源库类型列表成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询资源库类型列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取资源库类型详细信息。
     * @param libraryId 类型ID
     * @return 类型详情
     */
    @ApiOperation("获取资源库类型详细信息")
    @GetMapping(value = "/{libraryId}")
    public ApiResponse<AirpResourceLibrary> getInfo(@PathVariable("libraryId") @NotNull(message = "资源库ID不能为空") Long libraryId)
    {
        try {
            AirpResourceLibrary airpResourceLibrary = airpResourceLibraryService.selectAirpResourceLibraryByLibraryId(libraryId);
            if (airpResourceLibrary == null) {
                return ApiResponse.error(ResponseCode.NOT_FOUND, "资源库类型不存在");
            }
            return ApiResponse.success(airpResourceLibrary, "获取资源库类型详细信息成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "获取资源库类型详细信息失败：" + e.getMessage());
        }
    }

    /**
     * 新增资源库类型。
     * @param airpResourceLibrary 类型实体
     * @return 新增结果
     */
    @ApiOperation("新增资源库类型")
    @PostMapping
    public ApiResponse<Object> add(@RequestBody AirpResourceLibrary airpResourceLibrary)
    {
        try {
            // 从Token中获取当前用户信息（安全）
            Long currentUserId = SecurityUtils.getUserId();
            String currentUsername = SecurityUtils.getUsername();
            
            // 设置创建者和更新者信息
            airpResourceLibrary.setCreateBy(String.valueOf(currentUserId));
            airpResourceLibrary.setCreateUser(currentUsername);
            airpResourceLibrary.setUpdateBy(String.valueOf(currentUserId));
            airpResourceLibrary.setUpdateUser(currentUsername);
            
            int result = airpResourceLibraryService.insertAirpResourceLibrary(airpResourceLibrary);
            if (result > 0) {
                Map<String, Object> data = new HashMap<>();
                data.put("libraryId", airpResourceLibrary.getLibraryId());
                data.put("libraryName", airpResourceLibrary.getLibraryName());
                return ApiResponse.success(data, "新增资源库类型成功");
            } else {
                return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增资源库类型失败");
            }
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "新增资源库类型失败：" + e.getMessage());
        }
    }

    /**
     * 修改资源库类型。
     * @param airpResourceLibrary 类型实体
     * @return 操作结果
     */
    @ApiOperation("修改资源库类型")
    @PutMapping
    public ApiResponse<Void> edit(@RequestBody AirpResourceLibrary airpResourceLibrary)
    {
        try {
            // 从Token中获取当前用户信息（安全）
            Long currentUserId = SecurityUtils.getUserId();
            String currentUsername = SecurityUtils.getUsername();
            
            // 设置更新者信息
            airpResourceLibrary.setUpdateBy(String.valueOf(currentUserId));
            airpResourceLibrary.setUpdateUser(currentUsername);
            
            int result = airpResourceLibraryService.updateAirpResourceLibrary(airpResourceLibrary);
            return result > 0 ? ApiResponse.success("修改资源库类型成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改资源库类型失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "修改资源库类型失败：" + e.getMessage());
        }
    }

    /**
     * 删除资源库类型。
     * @param libraryId 类型ID
     * @return 操作结果
     */
    @ApiOperation("删除资源库类型")
    @DeleteMapping("/{libraryId}")
    public ApiResponse<Void> remove(@PathVariable @NotNull(message = "资源库ID不能为空") Long libraryId)
    {
        try {
            int result = airpResourceLibraryService.deleteAirpResourceLibraryByLibraryId(libraryId);
            return result > 0 ? ApiResponse.success("删除资源库类型成功") : 
                   ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除资源库类型失败");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "删除资源库类型失败：" + e.getMessage());
        }
    }
} 