package com.airp.controller;

import com.airp.common.core.domain.ApiResponse;
import com.airp.service.biz.storage.StorageCapacityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * StorageController
 * 
 * <p>对象存储容量查询接口，提供用于工作台容量预警的统计数据。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "对象存储管理")
@RestController
@RequestMapping("/api/storage")
public class StorageController {

    @Resource
    private StorageCapacityService storageCapacityService;

    /**
     * 查询对象存储容量统计（已用/总量/剩余/占比）。
     * @return 统一响应封装的容量对象
     */
    @ApiOperation("查询对象存储容量统计")
    @GetMapping("/capacity")
    public ApiResponse<StorageCapacityService.Capacity> capacity() {
        return ApiResponse.success(storageCapacityService.getCapacity());
    }
}






