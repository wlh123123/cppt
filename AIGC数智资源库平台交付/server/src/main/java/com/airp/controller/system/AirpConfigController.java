package com.airp.controller.system;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.dto.request.config.ConfigEntryRequest;
import com.airp.model.dto.request.config.ConfigUpdateRequest;
import com.airp.model.dto.response.config.ConfigItemVO;
import com.airp.model.entity.config.AirpSysConfig;
import com.airp.service.config.ConfigManageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import cn.dev33.satoken.stp.StpUtil;

/**
 * AirpConfigController
 *
 * <p>配置中心接口类。</p>
 */
@Api(tags = "系统配置中心")
@RestController
@RequestMapping("/api/system/configs")
@Validated
public class AirpConfigController {

    @Resource
    private ConfigManageService configManageService;

    @ApiOperation(value = "查询配置项", notes = "可按 configKey 查询单项，或不传获取全部配置")
    @GetMapping
    public ApiResponse<List<ConfigItemVO>> listConfigs(
            @ApiParam("配置项标识") @RequestParam(value = "configKey", required = false) String configKey) {
        // 如果配置项不是“homepage”和“majorgroup”，则需要验证是否已登录
        String key = org.apache.commons.lang3.StringUtils.trimToEmpty(configKey);
        boolean isPublicKey = "homepage".equals(key) || "majorgroup".equals(key) || "common".equals(key);
        if (!isPublicKey && !StpUtil.isLogin()) {
            return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未登录，无法访问该配置");
        }

        List<ConfigItemVO> configVOList = configManageService.listConfigVOs(StringUtils.trimToNull(configKey));
        if (configVOList == null || configVOList.isEmpty()) {
            return ApiResponse.success(Collections.emptyList(), "暂无配置数据");
        }
        return ApiResponse.success(configVOList, "查询配置成功");
    }

    @ApiOperation(value = "批量更新配置项", notes = "前端可一次提交多个配置项，后端逐条更新")
    @PutMapping
    public ApiResponse<Integer> updateConfigs(@Valid @RequestBody ConfigUpdateRequest request) {
        // 一定要验证是否已登录
        if (!StpUtil.isLogin()) {
            return ApiResponse.error(ResponseCode.UNAUTHORIZED, "未登录，无法更新配置");
        }

        List<AirpSysConfig> configs = request.getItems().stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList());
        int count = configManageService.updateConfigs(configs);
        return ApiResponse.success(count, "更新配置成功");
    }

    private AirpSysConfig convertToEntity(ConfigEntryRequest request) {
        AirpSysConfig entity = new AirpSysConfig();
        entity.setConfigKey(request.getConfigKey().trim());
        entity.setConfigContent(request.getConfigContent());
        entity.setRemark(request.getRemark());
        entity.setDelFlag(StringUtils.defaultIfBlank(request.getDelFlag(), "0"));
        return entity;
    }
}