package com.airp.common.core.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.airp.common.core.domain.ApiResponse;
import com.airp.common.core.domain.ResponseCode;
import com.airp.model.external.org.Result;
import com.airp.service.org.OrgUserManageService;
import com.airp.common.utils.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * UserProfileInterceptor
 *
 * <p>认证和用户信息拦截器</p>
 * <p>1. 验证用户是否已登录，未登录则返回401</p>
 * <p>2. 已登录时，从会话中获取用户信息并设置到SecurityUtils</p>
 * <p>3. 白名单路径（认证相关接口）无需登录验证</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Component
public class UserProfileInterceptor implements HandlerInterceptor
{
    private static final Logger logger = LoggerFactory.getLogger(UserProfileInterceptor.class);
    
    @Resource
    private OrgUserManageService orgUserManageService;
    
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    /**
     * 白名单路径：这些路径不需要登录验证
     */
    private static final String[] WHITELIST_PATHS = {
        // ========== 统一认证SSO相关 ==========
        // 获取SSO登录地址（必须放行）
        "/api/sso/getSsoAuthUrl",
        // ticket验证登录（必须放行）
        "/api/sso/doLoginByTicket",
        // SSO入口
        "/api/sso/entry",
        // SSO相关所有接口
        "/api/sso/**",
        
        // ========== 本地登录相关 ==========
        // 本地登录
        "/api/login",
        // 登出
        "/api/logout",
        
        // ========== 公开接口 ==========
        // 公开API（如果有）
        "/api/public/**",
        
        // ========== 附件访问接口 ==========
        // 文件访问接口（/api/attachment/file?id=xxx，获取重定向URL）
        "/api/attachment/file",

        // ========== 下载接口 ==========
        // 临时公开，用于看课程
        "/api/resource/download/batch",
        
        // ========== 系统接口 ==========
        // 健康检查
        "/api/health",
        // Spring Actuator监控
        "/actuator/**",

        // ========= 配置接口 ===========
        // 主要是针对homepage和majorgroup这两个配置项要在未登录的时候能用
        "/api/system/configs",

        // ========= 学生端综合检索接口 ===========
        "/api/resource/comp-search",
        "/api/resource/library/list",

        // ========= 游客接口 ===========
        // 课程中心游客接口（支持所有子路径）
        "/api/course/visitor/**",

        // ========== 文档接口 ==========
        // Swagger UI
        "/swagger-ui/**",
        // Swagger资源
        "/swagger-resources/**",
        // Swagger API文档
        "/v2/api-docs",
        // OpenAPI 3.0文档
        "/v3/api-docs",
        // Knife4j文档
        "/doc.html",
        // 前端资源
        "/webjars/**",
        // 网站图标
        "/favicon.ico"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        // 1. 检查是否在白名单中
        if (isWhitelistPath(requestURI)) {
            logger.debug("白名单路径放行 | URI: {}", requestURI);
            return true;
        }

        // 2. 检查是否已登录
        if (!StpUtil.isLogin()) {
            logger.warn("未登录访问拒绝 | URI: {} | Method: {} | IP: {}",
                    requestURI,
                    request.getMethod(),
                    getClientIP(request));

            // 返回401未授权响应
            writeUnauthorizedResponse(response, "未登录，请先登录");
            // 拦截请求
            return false;
        }

        // 3. 已登录，获取并设置用户信息
        logger.debug("用户已登录 | LoginId: {}", StpUtil.getLoginId());

        try {
            // 诊断日志：检查Session状态
            Object cached = StpUtil.getSession().get("orgUserInfo");
            logger.info("Session检查 | URI: {} | LoginId: {} | SessionId: {} | orgUserInfo: {}",
                    requestURI,
                    StpUtil.getLoginId(),
                    StpUtil.getSession().getId(),
                    cached != null ? "存在" : "不存在");

            if (cached instanceof OrgUserManageService.UserVo) {
                OrgUserManageService.UserVo user = (OrgUserManageService.UserVo) cached;

                // 验证userId是否存在
                if (user.getId() == null) {
                    logger.error("用户信息中缺少userId | LoginId: {} | Username: {}",
                            StpUtil.getLoginId(), user.getUsername());

                    // 清除当前登录状态
                    StpUtil.logout();

                    // 返回401认证错误，要求重新登录
                    writeUnauthorizedResponse(response, "用户信息异常，请重新登录");
                    return false;
                }

                // 设置到SecurityUtils供业务层使用
                SecurityUtils.setCurrentUser(user);
                SecurityUtils.setCurrentUserId(user.getId());
                if (user.getUsername() != null) {
                    SecurityUtils.setCurrentUsername(user.getUsername());
                }

                logger.debug("用户信息已设置 | UserId: {} | Username: {}",
                        user.getId(), user.getUsername());
            } else {
                // 会话中没有用户信息，认为认证异常
                logger.error("Session丢失！会话中未找到用户信息 | LoginId: {} | SessionId: {} | URI: {} | Method: {}",
                        StpUtil.getLoginId(),
                        StpUtil.getSession().getId(),
                        requestURI,
                        request.getMethod());

                // 诊断日志：输出Session的详细信息
                logger.error("Session详情 | SessionTimeout: {} 秒 | TokenTimeout: {} 秒 | IsLogin: {}",
                        StpUtil.getSession().getTimeout(),
                        StpUtil.getTokenTimeout(),
                        StpUtil.isLogin());

                // 清除当前登录状态
                StpUtil.logout();

                // 返回401认证错误，要求重新登录
                writeUnauthorizedResponse(response, "认证信息异常，请重新登录");
                return false;
            }
        } catch (Exception e) {
            logger.error("获取用户信息失败 | LoginId: {}", StpUtil.getLoginId(), e);

            // 清除当前登录状态
            StpUtil.logout();

            // 返回401认证错误，要求重新登录
            writeUnauthorizedResponse(response, "认证信息获取失败，请重新登录");
            return false;
        }

        // 放行
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清理ThreadLocal，防止内存泄漏
        SecurityUtils.clear();
    }
    
    /**
     * 判断路径是否在白名单中
     * 
     * @param requestURI 请求URI
     * @return true-在白名单中，false-不在白名单中
     */
    private boolean isWhitelistPath(String requestURI) {
        for (String pattern : WHITELIST_PATHS) {
            if (pathMatches(pattern, requestURI)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 路径匹配（支持通配符 ** 和 *）
     * 
     * @param pattern 模式（如 /api/sso/** 或 /api/login）
     * @param path 实际路径
     * @return true-匹配，false-不匹配
     */
    private boolean pathMatches(String pattern, String path) {
        // 精确匹配
        if (pattern.equals(path)) {
            return true;
        }
        
        // 通配符匹配：/** 表示匹配后面所有路径
        if (pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 3);
            return path.startsWith(prefix);
        }
        
        // 通配符匹配：/* 表示匹配一级路径
        if (pattern.endsWith("/*")) {
            String prefix = pattern.substring(0, pattern.length() - 2);
            if (path.startsWith(prefix)) {
                String suffix = path.substring(prefix.length());
                return !suffix.contains("/") || "/".equals(suffix);
            }
        }
        
        return false;
    }
    
    /**
     * 写入401未授权响应
     * 
     * @param response HTTP响应
     * @param message 错误消息
     */
    private void writeUnauthorizedResponse(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        
        // 构建ApiResponse
        ApiResponse<Void> apiResponse = ApiResponse.error(
                ResponseCode.UNAUTHORIZED, 
                message
        );
        
        // 序列化为JSON
        String jsonResponse = objectMapper.writeValueAsString(apiResponse);
        
        // 写入响应
        PrintWriter writer = response.getWriter();
        writer.write(jsonResponse);
        writer.flush();
    }
    
    /**
     * 获取客户端真实IP
     */
    private String getClientIP(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多级代理的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}


