package com.airp.controller;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.common.utils.SecurityUtils;
import com.airp.config.OrgApiConfig;
import com.airp.model.external.org.Result;
import com.airp.service.org.OrgUserManageService;
import io.swagger.annotations.Api;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * UserController
 *
 * <p>工作台 - 用户信息获取与修改</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "单点登录管理")
@RestController
@RequestMapping("/api/user")
public class UserController {
    
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    @Resource
    private OrgUserManageService orgUserManageService;

    @Resource
    private OrgApiConfig orgApiConfig;

    /**
     * 获取当前登录用户信息。
     * @return 当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<OrgUserManageService.UserVo> me() {
        Long userId = SecurityUtils.getUserId();
        String token = orgApiConfig.getSaToken();
        Result<OrgUserManageService.UserVo> result = orgUserManageService.getUserInfo(String.valueOf(userId), token);
        
        // 打印返回的完整结果
        log.info("获取用户信息返回结果: result={}", result);
        if (result != null && result.getData() != null) {
            log.info("获取用户信息返回数据: data={}", result.getData());
        }
        
        if (result != null && result.getCode() != null && result.getCode() == 200) {
            return ApiResponse.success(result.getData());
        }
        String msg = result == null ? "获取用户信息失败" : result.getMessage();
        return ApiResponse.error(ResponseCode.INTERNAL_ERROR, msg);
    }

    /**
     * 修改当前用户信息（字段按需提交）。
     * @param body 用户信息变更对象
     * @return 操作结果
     */
    @PutMapping
    public ApiResponse<Object> update(@RequestBody OrgUserManageService.UserDTO body) {
        if (body == null) {
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "请求体不能为空");
        }
        if (body.getTenantCode() == null || body.getTenantCode().isEmpty()) {
            // 若未传，则尝试从配置兜底
            body.setTenantCode(orgApiConfig.getXTenantKey());
        }
        Result result = orgUserManageService.updateUser(body, orgApiConfig.getSaToken());
        if (result != null && result.getCode() != null && result.getCode() == 200) {
            return ApiResponse.success(null, "更新成功");
        }
        String msg = result == null ? "更新失败" : result.getMessage();
        return ApiResponse.error(ResponseCode.INTERNAL_ERROR, msg);
    }
}






