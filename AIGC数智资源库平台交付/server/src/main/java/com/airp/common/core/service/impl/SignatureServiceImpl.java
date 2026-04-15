package com.airp.common.core.service.impl;

import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import com.airp.common.core.domain.SignatureRequest;
import com.airp.common.core.service.SignatureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
//import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

/**
 * 签名验证服务实现类
 * 
 * @author airp
 */
@Service
public class SignatureServiceImpl implements SignatureService
{
//    @Autowired
//    private RedisTemplate<Object, Object> redisTemplate;
    
    @Value("${signature.expireTime:300000}")
    private long expireTime;
    
    @Value("${signature.nonceExpireTime:300000}")
    private long nonceExpireTime;
    
    private static final String NONCE_KEY_PREFIX = "signature:nonce:";
    private static final String APP_SECRET_KEY_PREFIX = "signature:app:";

    @Override
    public boolean verifySignature(SignatureRequest request)
    {
        try
        {
            // 1. 检查时间戳
            if (!isTimestampValid(request.getTimestamp()))
            {
                return false;
            }
            
            // 2. 检查nonce是否已使用
            if (isNonceUsed(request.getNonce()))
            {
                return false;
            }
            
            // 3. 获取AppSecret
            String appSecret = getAppSecret(request.getAppKey());
            if (appSecret == null)
            {
                return false;
            }
            
            // 4. 重新生成签名进行对比
            String expectedSign = generateSignature(request.getAppKey(), appSecret, 
                buildParamString(request.getParams()), request.getBody(), request.getTimestamp());
            
            boolean isValid = expectedSign.equals(request.getSign());
            
            // 5. 如果签名有效，标记nonce为已使用
            if (isValid)
            {
                markNonceAsUsed(request.getNonce());
            }
            
            return isValid;
        }
        catch (Exception e)
        {
            return false;
        }
    }

    @Override
    public String generateSignature(String appKey, String appSecret, String params, String body, Long timestamp)
    {
        // 构建签名字符串：AppSecret + params + body + timestamp + AppSecret
        StringBuilder signString = new StringBuilder();
        signString.append(appSecret);
        
        if (params != null && !params.isEmpty())
        {
            signString.append(params);
        }
        
        if (body != null && !body.isEmpty())
        {
            signString.append(body);
        }
        
        signString.append(timestamp);
        signString.append(appSecret);
        
        // 使用HMAC-SHA256生成签名
        HMac hMac = new HMac(HmacAlgorithm.HmacSHA256, appSecret.getBytes());
        return hMac.digestHex(signString.toString());
    }

    @Override
    public boolean isTimestampValid(Long timestamp)
    {
        if (timestamp == null)
        {
            return false;
        }
        
        long currentTime = System.currentTimeMillis();
        long diff = Math.abs(currentTime - timestamp);
        
        // 时间戳有效期5分钟
        return diff <= expireTime;
    }

    @Override
    public boolean isNonceUsed(String nonce)
    {
//        if (nonce == null || nonce.isEmpty())
//        {
//            return true;
//        }
//
//        String key = NONCE_KEY_PREFIX + nonce;
//        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
        return true;
    }

    @Override
    public void markNonceAsUsed(String nonce)
    {
//        if (nonce != null && !nonce.isEmpty())
//        {
//            String key = NONCE_KEY_PREFIX + nonce;
//            redisTemplate.opsForValue().set(key, "1", nonceExpireTime, TimeUnit.MILLISECONDS);
//        }
    }
    
    /**
     * 构建参数字符串
     */
    private String buildParamString(Map<String, Object> params)
    {
        if (params == null || params.isEmpty())
        {
            return "";
        }
        
        // 按参数名排序
        TreeMap<String, Object> sortedParams = new TreeMap<>(params);
        
        StringBuilder paramString = new StringBuilder();
        for (Map.Entry<String, Object> entry : sortedParams.entrySet())
        {
            if (paramString.length() > 0)
            {
                paramString.append("&");
            }
            paramString.append(entry.getKey()).append("=").append(entry.getValue());
        }
        
        return paramString.toString();
    }
    
    /**
     * 获取AppSecret（这里应该从数据库或配置中获取）
     */
    private String getAppSecret(String appKey)
    {
        // TODO: 从数据库或配置中获取AppSecret
        // 这里先使用硬编码，实际应该从数据库查询
//        if ("test_app_key".equals(appKey))
//        {
//            return "test_app_secret_123456";
//        }
//
//        // 从Redis缓存中获取
//        String key = APP_SECRET_KEY_PREFIX + appKey;
//        Object appSecret = redisTemplate.opsForValue().get(key);
//
//        return appSecret != null ? appSecret.toString() : null;
        return null;
    }
} 