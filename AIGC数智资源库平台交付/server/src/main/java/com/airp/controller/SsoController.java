package com.airp.controller;

import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.service.sso.SsoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

/**
 * SsoController
 *
 * <p>统一登录（SSO）对接控制器：生成登录地址、提供跳转入口、处理回调与校票登陆。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Api(tags = "单点登录管理")
@RestController
@RequestMapping("/api/sso")
public class SsoController {

    @Autowired
    private SsoService ssoService;

    /**
     * 返回 SSO 认证中心登录地址（前端直回）。
     * @param redirectUrl 前端回跳地址
     * @return 登录地址
     */
    @ApiOperation("获取SSO认证中心登录地址")
    @GetMapping("/getSsoAuthUrl")
    public ApiResponse<String> getSsoAuthUrl(@RequestParam("redirectUrl") String redirectUrl) {
        if (!ssoService.isSsoEnabled()) {
            return ApiResponse.success("", "本地登录模式，未启用SSO");
        }

        return ApiResponse.success(ssoService.getSsoAuthUrl(redirectUrl), "生成SSO登录地址成功");
    }

    /**
     * 根据 ticket 登录（与示例接口名对齐），返回本地 token。
     * @param ticket 票据
     * @return 登录成功后的 token
     */
    @ApiOperation("验票换Token")
    @GetMapping("/doLoginByTicket")
    public ApiResponse<Object> doLoginByTicket(@RequestParam("ticket") String ticket) {
        if (!StringUtils.hasText(ticket)) {
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "ticket 不能为空");
        }

        return ApiResponse.success(ssoService.doLoginByTicket(ticket), "登录成功");
    }

    /**
     * 小程序账号密码登录入口，先调用统一认证接口，再复用票据登录流程。
     */
    @ApiOperation("账号密码登录（小程序）")
    @PostMapping("/loginByAccount")
    public ApiResponse<Object> loginByAccount(@RequestBody AccountLoginRequest request) {
        if (request == null || !StringUtils.hasText(request.getUsername()) || !StringUtils.hasText(request.getPassword())) {
            return ApiResponse.error(ResponseCode.PARAM_ERROR, "用户名和密码不能为空");
        }
        return ApiResponse.success(
                ssoService.doLoginByAccount(request.getUsername().trim(), request.getPassword()),
                "登录成功");
    }

    /**
     * 全局异常拦截。
     * @param e 异常
     * @return 错误响应
     */
    @ExceptionHandler
    public ApiResponse<Object> handlerException(Exception e) {
        return ApiResponse.error(ResponseCode.INTERNAL_ERROR, e.getMessage());
    }

    @Data
    public static class AccountLoginRequest {
        private String username;
        private String password;
    }
}


