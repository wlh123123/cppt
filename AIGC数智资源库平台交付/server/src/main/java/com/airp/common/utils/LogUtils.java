package com.airp.common.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 日志工具类
 * 
 * <p>提供统一的日志记录方法，支持：</p>
 * <ul>
 *   <li>TraceId链路追踪</li>
 *   <li>方法入口/出口日志</li>
 *   <li>异常日志</li>
 *   <li>参数自动序列化为JSON（避免循环引用）</li>
 * </ul>
 *
 * @author airp
 * @version 1.0
 * @since 2025-10-09
 */
public class LogUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(LogUtils.class);
    
    // MDC Key 常量
    private static final String TRACE_ID = "traceId";
    private static final String USER_ID = "userId";
    private static final String USER_NAME = "userName";
    private static final String METHOD_NAME = "methodName";
    private static final String CLASS_NAME = "className";
    private static final String INPUT_PARAMS = "inputParams";
    private static final String OUTPUT_RESULT = "outputResult";
    private static final String EXECUTION_TIME = "executionTime";
    
    // JSON序列化器（避免循环引用）
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        // 配置ObjectMapper避免循环引用
        objectMapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        // 防止无限递归
        objectMapper.configure(SerializationFeature.FAIL_ON_SELF_REFERENCES, false);
    }
    
    /**
     * 生成TraceId
     * 
     * @return 生成的TraceId
     */
    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
    
    /**
     * 设置TraceId到MDC
     * 
     * @param traceId TraceId
     */
    public static void setTraceId(String traceId) {
        if (traceId != null && !traceId.isEmpty()) {
            MDC.put(TRACE_ID, traceId);
        }
    }
    
    /**
     * 获取当前TraceId
     * 
     * @return TraceId，如果不存在则返回null
     */
    public static String getTraceId() {
        return MDC.get(TRACE_ID);
    }
    
    /**
     * 获取或生成TraceId
     * 如果当前上下文中没有TraceId，则生成一个新的
     * 
     * @return TraceId
     */
    public static String getOrGenerateTraceId() {
        String traceId = getTraceId();
        if (traceId == null || traceId.isEmpty()) {
            traceId = generateTraceId();
            setTraceId(traceId);
        }
        return traceId;
    }
    
    /**
     * 设置用户信息到MDC
     * 
     * @param userId 用户ID
     * @param userName 用户名
     */
    public static void setUserInfo(String userId, String userName) {
        if (userId != null) {
            MDC.put(USER_ID, userId);
        }
        if (userName != null) {
            MDC.put(USER_NAME, userName);
        }
    }
    
    /**
     * 清除MDC中的所有信息
     */
    public static void clearMdc() {
        MDC.clear();
    }
    
    /**
     * 清除TraceId
     */
    public static void clearTraceId() {
        MDC.remove(TRACE_ID);
    }
    
    /**
     * 记录方法入口日志
     * 
     * @param className 类名
     * @param methodName 方法名
     * @param params 方法参数
     */
    public static void logMethodEntry(String className, String methodName, Object... params) {
        try {
            MDC.put(CLASS_NAME, className);
            MDC.put(METHOD_NAME, methodName);
            
            String paramsJson = serializeParams(params);
            MDC.put(INPUT_PARAMS, paramsJson);
            
            Logger methodLogger = LoggerFactory.getLogger(className);
            methodLogger.info("Method Entry: {}.{} | TraceId: {} | Params: {}", 
                    className, methodName, getOrGenerateTraceId(), paramsJson);
        } catch (Exception e) {
            logger.error("Error logging method entry", e);
        }
    }
    
    /**
     * 记录方法入口日志（简化版）
     * 
     * @param methodName 方法名
     * @param params 方法参数
     */
    public static void logMethodEntry(String methodName, Object... params) {
        StackTraceElement caller = getCallerInfo();
        logMethodEntry(caller.getClassName(), methodName, params);
    }
    
    /**
     * 记录方法退出日志
     * 
     * @param className 类名
     * @param methodName 方法名
     * @param result 返回结果
     * @param executionTimeMs 执行时间（毫秒）
     */
    public static void logMethodExit(String className, String methodName, Object result, long executionTimeMs) {
        try {
            String resultJson = serializeResult(result);
            MDC.put(OUTPUT_RESULT, resultJson);
            MDC.put(EXECUTION_TIME, String.valueOf(executionTimeMs));
            
            Logger methodLogger = LoggerFactory.getLogger(className);
            methodLogger.info("Method Exit: {}.{} | TraceId: {} | ExecutionTime: {}ms | Result: {}", 
                    className, methodName, getTraceId(), executionTimeMs, resultJson);
        } catch (Exception e) {
            logger.error("Error logging method exit", e);
        } finally {
            // 清理MDC中的临时字段
            MDC.remove(INPUT_PARAMS);
            MDC.remove(OUTPUT_RESULT);
            MDC.remove(EXECUTION_TIME);
            MDC.remove(METHOD_NAME);
            MDC.remove(CLASS_NAME);
        }
    }
    
    /**
     * 记录方法退出日志（简化版）
     * 
     * @param methodName 方法名
     * @param result 返回结果
     */
    public static void logMethodExit(String methodName, Object result) {
        StackTraceElement caller = getCallerInfo();
        logMethodExit(caller.getClassName(), methodName, result, 0L);
    }
    
    /**
     * 记录错误日志
     * 
     * @param className 类名
     * @param methodName 方法名
     * @param exception 异常
     * @param params 方法参数
     */
    public static void logError(String className, String methodName, Exception exception, Object... params) {
        try {
            MDC.put(CLASS_NAME, className);
            MDC.put(METHOD_NAME, methodName);
            
            String paramsJson = serializeParams(params);
            MDC.put(INPUT_PARAMS, paramsJson);
            
            Logger methodLogger = LoggerFactory.getLogger(className);
            methodLogger.error("Method Error: {}.{} | TraceId: {} | Params: {} | Exception: {}", 
                    className, methodName, getTraceId(), paramsJson, exception.getMessage(), exception);
        } catch (Exception e) {
            logger.error("Error logging exception", e);
        } finally {
            // 清理MDC
            MDC.remove(INPUT_PARAMS);
            MDC.remove(METHOD_NAME);
            MDC.remove(CLASS_NAME);
        }
    }
    
    /**
     * 记录错误日志（简化版）
     * 
     * @param methodName 方法名
     * @param exception 异常
     * @param params 方法参数
     */
    public static void logError(String methodName, Exception exception, Object... params) {
        StackTraceElement caller = getCallerInfo();
        logError(caller.getClassName(), methodName, exception, params);
    }
    
    /**
     * 序列化参数为JSON（避免循环引用）
     * 
     * @param params 参数数组
     * @return JSON字符串
     */
    private static String serializeParams(Object... params) {
        if (params == null || params.length == 0) {
            return "[]";
        }
        
        try {
            // 脱敏处理
            Object[] sanitizedParams = sanitizeParams(params);
            return objectMapper.writeValueAsString(sanitizedParams);
        } catch (JsonProcessingException e) {
            logger.warn("Failed to serialize params, using toString()", e);
            return paramsToString(params);
        } catch (Exception e) {
            logger.warn("Unexpected error serializing params", e);
            return "[ERROR_SERIALIZING_PARAMS]";
        }
    }
    
    /**
     * 序列化返回结果为JSON（避免循环引用）
     * 
     * @param result 返回结果
     * @return JSON字符串
     */
    private static String serializeResult(Object result) {
        if (result == null) {
            return "null";
        }
        
        try {
            // 限制结果大小，避免日志过大
            String json = objectMapper.writeValueAsString(result);
            if (json.length() > 2000) {
                return json.substring(0, 2000) + "... (truncated)";
            }
            return json;
        } catch (JsonProcessingException e) {
            logger.warn("Failed to serialize result, using toString()", e);
            String str = result.toString();
            return str.length() > 500 ? str.substring(0, 500) + "..." : str;
        } catch (Exception e) {
            logger.warn("Unexpected error serializing result", e);
            return "[ERROR_SERIALIZING_RESULT]";
        }
    }
    
    /**
     * 参数脱敏处理
     * 
     * @param params 原始参数
     * @return 脱敏后的参数
     */
    private static Object[] sanitizeParams(Object[] params) {
        if (params == null || params.length == 0) {
            return params;
        }
        
        Object[] sanitized = new Object[params.length];
        for (int i = 0; i < params.length; i++) {
            sanitized[i] = sanitizeValue(params[i]);
        }
        return sanitized;
    }
    
    /**
     * 脱敏单个值
     * 
     * @param value 原始值
     * @return 脱敏后的值
     */
    private static Object sanitizeValue(Object value) {
        if (value == null) {
            return null;
        }
        
        // 如果是Map，检查敏感字段
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = new HashMap<>((Map<String, Object>) value);
            for (String key : map.keySet()) {
                if (isSensitiveField(key)) {
                    map.put(key, "******");
                }
            }
            return map;
        }
        
        // 其他类型直接返回
        return value;
    }
    
    /**
     * 判断是否为敏感字段
     * 
     * @param fieldName 字段名
     * @return 是否敏感
     */
    private static boolean isSensitiveField(String fieldName) {
        if (fieldName == null) {
            return false;
        }
        String lowerCase = fieldName.toLowerCase();
        return lowerCase.contains("password") 
                || lowerCase.contains("pwd")
                || lowerCase.contains("secret")
                || lowerCase.contains("token")
                || lowerCase.contains("accesskey")
                || lowerCase.contains("privatekey");
    }
    
    /**
     * 参数转字符串（降级方案）
     * 
     * @param params 参数数组
     * @return 字符串表示
     */
    private static String paramsToString(Object[] params) {
        if (params == null || params.length == 0) {
            return "[]";
        }
        
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < params.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            if (params[i] == null) {
                sb.append("null");
            } else {
                String str = params[i].toString();
                sb.append(str.length() > 100 ? str.substring(0, 100) + "..." : str);
            }
        }
        sb.append("]");
        return sb.toString();
    }
    
    /**
     * 获取调用者信息
     * 
     * @return 调用栈信息
     */
    private static StackTraceElement getCallerInfo() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        // 0: getStackTrace, 1: getCallerInfo, 2: logXxx方法, 3: 真正的调用者
        if (stackTrace.length > 3) {
            return stackTrace[3];
        }
        return stackTrace[stackTrace.length - 1];
    }
    
    /**
     * 获取异常堆栈信息
     * 
     * @param throwable 异常
     * @return 堆栈字符串
     */
    public static String getStackTrace(Throwable throwable) {
        if (throwable == null) {
            return "";
        }
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        return sw.toString();
    }
}





















