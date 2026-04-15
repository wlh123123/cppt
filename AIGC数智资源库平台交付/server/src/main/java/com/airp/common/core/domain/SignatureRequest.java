package com.airp.common.core.domain;

import lombok.Getter;
import lombok.Setter;
import java.util.Map;

/**
 * SignatureRequest
 * 
 * <p>用于签名校验的请求载体，包含 appKey、时间戳、随机数、签名及扩展参数</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-08-01
 */
@Getter
@Setter
public class SignatureRequest
{
    /** AppKey */
    private String appKey;
    
    /** 时间戳 */
    private Long timestamp;
    
    /** 随机数 */
    private String nonce;
    
    /** 签名 */
    private String sign;
    
    /** 请求参数 */
    private Map<String, Object> params;
    
    /** 请求体 */
    private String body;

    public SignatureRequest()
    {
    }

    public SignatureRequest(String appKey, Long timestamp, String nonce, String sign)
    {
        this.appKey = appKey;
        this.timestamp = timestamp;
        this.nonce = nonce;
        this.sign = sign;
    }
} 