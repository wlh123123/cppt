package com.airp.common.filter;

import com.airp.common.utils.LogUtils;
import com.airp.common.utils.SecurityUtils;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * TraceId过滤器
 * 
 * <p>为每个HTTP请求自动生成或传递TraceId，用于链路追踪</p>
 * <p>优先级最高，确保所有请求都有TraceId</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-10-09
 */
@Component
@Order(1)
public class TraceIdFilter implements Filter {
    
    private static final String TRACE_ID_HEADER = "X-Trace-Id";
    private static final String REQUEST_ID_HEADER = "X-Request-Id";
    
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // 初始化逻辑（如果需要）
    }
    
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        
        try {
            // 1. 尝试从请求头获取TraceId
            String traceId = httpRequest.getHeader(TRACE_ID_HEADER);
            if (traceId == null || traceId.isEmpty()) {
                traceId = httpRequest.getHeader(REQUEST_ID_HEADER);
            }
            
            // 2. 如果没有，则生成新的TraceId
            if (traceId == null || traceId.isEmpty()) {
                traceId = LogUtils.generateTraceId();
            }
            
            // 3. 设置TraceId到MDC
            com.airp.common.utils.LogUtils.setTraceId(traceId);
            
            // 4. 设置用户信息到MDC（如果已登录）
            try {
                Long userId = SecurityUtils.getUserId();
                String userName = SecurityUtils.getUsername();
                com.airp.common.utils.LogUtils.setUserInfo(String.valueOf(userId), userName);
            } catch (Exception e) {
                // 如果获取用户信息失败，忽略（可能未登录）
            }
            
            // 5. 将TraceId添加到响应头
            httpResponse.setHeader(TRACE_ID_HEADER, traceId);
            
            // 6. 继续请求链
            chain.doFilter(request, response);
            
        } finally {
            // 7. 请求结束后清理MDC，避免内存泄漏
            com.airp.common.utils.LogUtils.clearMdc();
        }
    }
    
    @Override
    public void destroy() {
        // 清理逻辑（如果需要）
    }
}





















