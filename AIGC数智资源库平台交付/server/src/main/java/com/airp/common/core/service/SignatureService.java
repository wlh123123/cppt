package com.airp.common.core.service;

import com.airp.common.core.domain.SignatureRequest;

/**
 * 签名验证服务接口
 * 
 * @author airp
 */
public interface SignatureService
{
    /**
     * 验证签名
     * 
     * @param request 签名请求
     * @return 验证结果
     */
    boolean verifySignature(SignatureRequest request);
    
    /**
     * 生成签名
     * 
     * @param appKey AppKey
     * @param appSecret AppSecret
     * @param params 参数
     * @param body 请求体
     * @param timestamp 时间戳
     * @return 签名
     */
    String generateSignature(String appKey, String appSecret, String params, String body, Long timestamp);
    
    /**
     * 检查时间戳是否有效
     * 
     * @param timestamp 时间戳
     * @return 是否有效
     */
    boolean isTimestampValid(Long timestamp);
    
    /**
     * 检查nonce是否已使用
     * 
     * @param nonce 随机数
     * @return 是否已使用
     */
    boolean isNonceUsed(String nonce);
    
    /**
     * 标记nonce为已使用
     * 
     * @param nonce 随机数
     */
    void markNonceAsUsed(String nonce);
} 