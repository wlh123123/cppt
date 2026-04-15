package com.airp.controller.activity;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.mapper.AirpActivityLogMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ActivityController
 * 
 * <p>行为流水：查询最近操作，支持我的/全局范围与数量限制。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "行为流水")
@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired
    private AirpActivityLogMapper activityLogMapper;

    /**
     * 最近操作。
     *
     * @param limit 条数限制，默认6
     * @param scope 作用域：mine（我的）或 all（全部），默认 mine
     * @return rows 与 total 的结果对象
     */
    @ApiOperation("最近操作")
    @GetMapping("/recent")
    public ApiResponse<Object> recent(@RequestParam(defaultValue = "6") Integer limit,
                                      @RequestParam(defaultValue = "mine") String scope) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("limit", limit);
            if ("mine".equalsIgnoreCase(scope)) {
                params.put("scope", "mine");
                params.put("userId", SecurityUtils.getUserId());
            }
            List<Map<String, Object>> rows = activityLogMapper.selectRecent(params);
            Map<String, Object> resp = new HashMap<>();
            resp.put("rows", rows);
            resp.put("total", rows != null ? rows.size() : 0);
            return ApiResponse.success(resp, "查询成功");
        } catch (Exception e) {
            return ApiResponse.error(ResponseCode.INTERNAL_ERROR, "查询失败: " + e.getMessage());
        }
    }
}
















