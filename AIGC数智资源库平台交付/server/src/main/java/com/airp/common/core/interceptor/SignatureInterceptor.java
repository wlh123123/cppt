package com.airp.common.core.interceptor;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import com.airp.common.core.domain.ErrorResponse;
import com.airp.common.core.domain.SignatureRequest;
import com.airp.common.core.service.SignatureService;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 签名验证拦截器
 * 
 * @author airp
 */
// @Component  // 暂时注释掉，避免Bean冲突
public class SignatureInterceptor implements HandlerInterceptor
{
    //@Autowired
    private SignatureService signatureService;
    
    @Value("${signature.enabled:true}")
    private boolean signatureEnabled;
    
    @Value("${signature.app-key-header:App-Key}")
    private String appKeyHeader;
    
    @Value("${signature.timestamp-header:Timestamp}")
    private String timestampHeader;
    
    @Value("${signature.nonce-header:Nonce}")
    private String nonceHeader;
    
    @Value("${signature.sign-header:Sign}")
    private String signHeader;
    
    @Value("${signature.expire-time:300}")
    private long expireTime;
    
    @Value("${signature.nonce-expire-time:300}")
    private long nonceExpireTime;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception
    {
        // 如果签名验证未启用，直接放行
        if (!signatureEnabled)
        {
            return true;
        }
        
        // 获取签名相关请求头
        String appKey = request.getHeader(appKeyHeader);
        String timestampStr = request.getHeader(timestampHeader);
        String nonce = request.getHeader(nonceHeader);
        String sign = request.getHeader(signHeader);
        
        // 检查必要参数
        if (!StringUtils.hasText(appKey) || !StringUtils.hasText(timestampStr) || 
            !StringUtils.hasText(nonce) || !StringUtils.hasText(sign))
        {
            writeErrorResponse(response, ErrorResponse.paramError("signature", "缺少必要的签名参数"));
            return false;
        }
        
        try
        {
            Long timestamp = Long.parseLong(timestampStr);
            
            // 构建签名请求对象
            SignatureRequest signatureRequest = new SignatureRequest(appKey, timestamp, nonce, sign);
            
            // 添加请求参数
            Map<String, Object> params = new HashMap<>();
            request.getParameterMap().forEach((key, values) -> {
                if (values != null && values.length > 0)
                {
                    params.put(key, values[0]);
                }
            });
            signatureRequest.setParams(params);
            
            // 验证签名
            if (!signatureService.verifySignature(signatureRequest))
            {
                writeErrorResponse(response, ErrorResponse.signatureError("签名验证失败"));
                return false;
            }
            
            return true;
        }
        catch (NumberFormatException e)
        {
            writeErrorResponse(response, ErrorResponse.paramError("timestamp", "时间戳格式错误"));
            return false;
        }
        catch (Exception e)
        {
            writeErrorResponse(response, ErrorResponse.internalError("签名验证异常: " + e.getMessage()));
            return false;
        }
    }
    
    /**
     * 写入错误响应
     */
    private void writeErrorResponse(HttpServletResponse response, ErrorResponse errorResponse) throws IOException
    {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
} 