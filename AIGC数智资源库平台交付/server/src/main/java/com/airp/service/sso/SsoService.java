package com.airp.service.sso;

import cn.dev33.satoken.sso.model.SaCheckTicketResult;
import cn.dev33.satoken.sso.processor.SaSsoClientProcessor;
import cn.dev33.satoken.stp.StpUtil;
import com.airp.common.utils.SecurityUtils;
import com.airp.config.OrgApiConfig;
import com.airp.config.SsoApiConfig;
import com.airp.model.external.org.Result;
import com.airp.service.org.OrgUserManageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * SsoService
 *
 * <p>SSO 单点登录业务服务类：处理 SSO 登录相关的业务逻辑。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/21
 */
@Service
public class SsoService {

    private static final Logger log = LoggerFactory.getLogger(SsoService.class);

    /**
     * 登录ID前缀
     */
    private static final String LOGIN_ID_PREFIX = "jxzy:";

    /**
     * SSO 验票回调地址
     */
    private static final String TICKET_CALLBACK_PATH = "/api/sso/doLoginByTicket";

    /**
     * SSO 登录路由路径
     */
    private static final String SSO_LOGIN_ROUTE = "/#/salogin";

    /**
     * URL 编码字符集
     */
    private static final String URL_ENCODING = "UTF-8";

    /**
     * 成功响应码
     */
    private static final Integer SUCCESS_CODE = 200;

    @Autowired
    private SsoApiConfig ssoApiConfig;

    @Resource
    private OrgApiConfig orgApiConfig;

    @Resource
    private OrgUserManageService orgUserManageService;

    @Resource
    private RestTemplate restTemplate;

    /**
     * 生成 SSO 认证中心登录地址。
     * @param redirectUrl 前端回跳地址
     * @return 登录地址
     */
    public String getSsoAuthUrl(String redirectUrl) {
        log.info("生成SSO登录地址，redirectUrl: {}", redirectUrl);
        String authUrl = buildSsoSaloginUrl(redirectUrl);
        log.debug("生成的SSO登录地址: {}", authUrl);
        return authUrl;
    }

    /**
     * 检查 SSO 是否启用。
     * @return 是否启用
     */
    public boolean isSsoEnabled() {
        return ssoApiConfig.isEnabled();
    }

    /**
     * 通过账号密码调用统一认证登录接口，成功后复用票据登录逻辑。
     * @param username 账号
     * @param password 密码
     * @return 登录成功后的 token 信息
     */
    public Map<String, Object> doLoginByAccount(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }

        String loginUrl = ssoApiConfig.getValidateBaseUrl() + ssoApiConfig.getLoginPath();
        log.info("调用统一认证账号密码登录接口，username: {}, url: {}", username, loginUrl);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String token = StringUtils.hasText(ssoApiConfig.getLoginToken())
                ? ssoApiConfig.getLoginToken()
                : orgApiConfig.getSaToken();
        if (StringUtils.hasText(token)) {
            headers.add("satoken", token);
        }
        if (StringUtils.hasText(ssoApiConfig.getTenantCode())) {
            headers.add("tenantCode", ssoApiConfig.getTenantCode());
        }

        Map<String, String> body = new HashMap<>(2);
        body.put("username", username);
        body.put("password", password);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(body, headers);
        ResponseEntity<SsoLoginResult> response = restTemplate.exchange(
                loginUrl,
                HttpMethod.POST,
                requestEntity,
                SsoLoginResult.class
        );

        SsoLoginResult result = response.getBody();
        if (result == null) {
            throw new IllegalStateException("统一认证接口返回为空");
        }
        if (!SUCCESS_CODE.equals(result.getCode()) || !StringUtils.hasText(result.getData())) {
            throw new IllegalStateException("统一认证登录失败：" + result.getMessage());
        }

        log.info("统一认证账号密码登录成功，准备拉取用户信息，标识={}", result.getData());

        Result<OrgUserManageService.UserVo> userInfoResult = this.getUserInfo(result.getData());
        if (userInfoResult == null || !SUCCESS_CODE.equals(userInfoResult.getCode()) || userInfoResult.getData() == null) {
            throw new IllegalStateException("获取用户信息失败：" +
                    (userInfoResult != null ? userInfoResult.getMessage() : "结果为空"));
        }

        OrgUserManageService.UserVo userInfo = userInfoResult.getData();
        if (userInfo.getId() == null) {
            throw new IllegalStateException("用户信息缺少ID，无法完成登录");
        }

        Long userId = userInfo.getId();
        String loginId = LOGIN_ID_PREFIX + userId;
        StpUtil.login(loginId);
        cacheUserContext(userInfo, username);

        log.info("账号密码登录成功，userId={}, username={}, token={}",
                userId, SecurityUtils.getUsername(), StpUtil.getTokenValue());
        return Collections.singletonMap("token", StpUtil.getTokenValue());
    }

    /**
     * 根据 ticket 登录，返回本地 token。
     * @param ticket 票据
     * @return token 信息
     */
    public Map<String, Object> doLoginByTicket(String ticket) {
        log.info("开始处理SSO票据登录，ticket: {}", ticket);

        SaCheckTicketResult ctr = SaSsoClientProcessor.instance.checkTicket(ticket, TICKET_CALLBACK_PATH);
        log.info("SSO验票成功，loginId: {}, remainSessionTimeout: {}", ctr.loginId, ctr.remainSessionTimeout);

        StpUtil.login(ctr.loginId, ctr.remainSessionTimeout);

        try {
            String loginIdStr = String.valueOf(ctr.loginId).replace(LOGIN_ID_PREFIX, "");
            log.info("解析登录ID，原始loginId: {}, 解析后userId: {}", ctr.loginId, loginIdStr);

            Long userId = Long.valueOf(loginIdStr);

            // 先设置userId作为兜底
            SecurityUtils.setCurrentUserId(userId);
            // userId兜底作为用户名，以免获取用户信息接口不成功
            SecurityUtils.setCurrentUsername(loginIdStr);

            Result<OrgUserManageService.UserVo> result =
                    orgUserManageService.getUserInfo(String.valueOf(userId), orgApiConfig.getSaToken());

            if (result != null && result.getCode() != null && result.getCode().equals(SUCCESS_CODE) && result.getData() != null) {
                log.info("获取用户信息成功，userId: {}, username: {}", result.getData().getId(), result.getData().getUsername());
                cacheUserContext(result.getData(), loginIdStr);
            } else {
                log.warn("获取用户信息失败或返回空，userId: {}, resultCode: {}，使用userId作为用户名",
                        userId, result != null ? result.getCode() : "null");
            }
        } catch (Exception e) {
            log.error("处理用户信息时发生异常，loginId: {}", ctr.loginId, e);
        }

        String tokenValue = StpUtil.getTokenValue();
        log.info("SSO登录成功，生成token，当前用户名: {}", SecurityUtils.getUsername());
        return Collections.singletonMap("token", tokenValue);
    }

    /**
     * 生成与认证中心前端路由匹配的 salogin 地址。
     */
    private String buildSsoSaloginUrl(String redirectUrl) {
        String base = ssoApiConfig.getBaseUrl();
        String tenant = ssoApiConfig.getTenantCode();
        String client = ssoApiConfig.getClient();
        String redirect = urlEncode(redirectUrl);

        StringBuilder sb = new StringBuilder();
        sb.append(base).append(SSO_LOGIN_ROUTE)
                .append("?tenantCode=").append(urlEncode(tenant))
                .append("&client=").append(urlEncode(client))
                .append("&redirect=").append(redirect);

        String url = sb.toString();
        log.debug("构建SSO登录URL，base: {}, tenant: {}, client: {}, redirectUrl: {}, 最终URL: {}",
                base, tenant, client, redirectUrl, url);
        return url;
    }

    /**
     * URL 编码工具方法。
     * @param s 待编码字符串
     * @return 编码后的字符串
     */
    private static String urlEncode(String s) {
        try {
            return URLEncoder.encode(s == null ? "" : s, URL_ENCODING);
        } catch (UnsupportedEncodingException e) {
            log.error("URL编码失败，字符串: {}", s, e);
            return s;
        }
    }

    /**
     * 缓存用户上下文信息到 Sa-Token Session 以及 SecurityUtils。
     * @param userInfo 外部用户信息
     * @param fallbackUsername 兜底用户名（外部接口缺失时使用）
     */
    private void cacheUserContext(OrgUserManageService.UserVo userInfo, String fallbackUsername) {
        if (userInfo == null) {
            log.warn("用户信息为空，无法写入Session");
            SecurityUtils.setCurrentUsername(fallbackUsername);
            return;
        }
        Long userId = userInfo.getId();
        if (userId != null) {
            SecurityUtils.setCurrentUserId(userId);
        }
        String username = resolveUsername(userInfo, fallbackUsername);
        SecurityUtils.setCurrentUsername(username);
        SecurityUtils.setCurrentUser(userInfo);

        StpUtil.getSession().set("orgUserInfo", userInfo);
        Object verify = StpUtil.getSession().get("orgUserInfo");
        if (verify != null) {
            log.info("Session设置验证 | 结果: 成功　| SessionId: {} | userId: {}",
                    StpUtil.getSession().getId(),
                    ((OrgUserManageService.UserVo) verify).getId());
        } else {
            log.error("Session设置验证 | 结果: 失败 | SessionId: {} | 设置后立即读取为null！",
                    StpUtil.getSession().getId());
        }
    }

    /**
     * 计算用户名，优先 username -> name -> fallback。
     */
    private String resolveUsername(OrgUserManageService.UserVo userInfo, String fallbackUsername) {
        if (userInfo != null) {
            if (StringUtils.hasText(userInfo.getUsername())) {
                return userInfo.getUsername();
            }
            if (StringUtils.hasText(userInfo.getName())) {
                return userInfo.getName();
            }
        }
        return StringUtils.hasText(fallbackUsername) ? fallbackUsername : "";
    }

    /**
     * 根据saToken获取登录用户信息（用于账密登录, 走sso服务，它的接口是: user/getUsreInfo）
     * @param saToken
     * @return
     */
    public Result<OrgUserManageService.UserVo> getUserInfo(String saToken) {
        String url = ssoApiConfig.getValidateBaseUrl() + ssoApiConfig.getUserPath();;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        String token = (saToken != null && !saToken.isEmpty()) ? saToken : orgApiConfig.getSaToken();
        if (token != null && !token.isEmpty()) {
            headers.add("satoken", token);
        }
        // 若有租户信息则一并传递
        String tenant = orgApiConfig.getXTenantKey();
        if (tenant != null && !tenant.isEmpty()) {
            headers.add("X-Tenant-Key", tenant);
        }

        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<OrgUserManageService.ResultUserType> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                OrgUserManageService.ResultUserType.class
        );

        // 打印原始返回报文
        log.info("getUserInfo 原始响应报文 - 状态码: {}, 响应体: {}", response.getStatusCode(), response.getBody());

        Result<OrgUserManageService.UserVo> result = response.getBody();
        if (result != null) {
            log.info("getUserInfo 返回结果 - code: {}, message: {}, data: {}",
                    result.getCode(), result.getMessage(), result.getData());
        }

        return result;
    }

    /**
     * 统一认证账号密码登录返回体
     */
    public static class SsoLoginResult extends Result<String> { }
}

