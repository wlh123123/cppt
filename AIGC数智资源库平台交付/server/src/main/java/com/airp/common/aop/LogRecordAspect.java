package com.airp.common.aop;

import com.airp.common.annotation.LogRecord;
import com.airp.common.utils.LogUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 日志记录切面
 * 
 * <p>自动记录标注了@LogRecord注解的方法的执行信息</p>
 * <p>包括：方法入口、参数、返回值、执行时间、异常等</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025-10-09
 */
@Aspect
@Component
@Order(2)
public class LogRecordAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(LogRecordAspect.class);
    
    /**
     * 切点：所有标注了@LogRecord的方法
     */
    @Pointcut("@annotation(com.airp.common.annotation.LogRecord)")
    public void logRecordPointcut() {
    }
    
    /**
     * 环绕通知：记录方法执行信息
     * 
     * @param joinPoint 切点
     * @return 方法返回值
     * @throws Throwable 方法抛出的异常
     */
    @Around("logRecordPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = method.getName();
        
        // 获取@LogRecord注解
        LogRecord logRecord = method.getAnnotation(LogRecord.class);
        if (logRecord == null) {
            // 如果方法上没有注解，尝试从类上获取
            logRecord = joinPoint.getTarget().getClass().getAnnotation(LogRecord.class);
        }
        
        // 获取方法参数
        Object[] args = joinPoint.getArgs();
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        Object result = null;
        Throwable exception = null;
        
        try {
            // 记录方法入口
            if (logRecord.logParams()) {
                Object[] filteredArgs = filterParams(args, logRecord.ignoreParamIndexes());
                LogUtils.logMethodEntry(className, methodName, filteredArgs);
            } else {
                com.airp.common.utils.LogUtils.logMethodEntry(className, methodName);
            }
            
            // 执行目标方法
            result = joinPoint.proceed();
            
            return result;
            
        } catch (Throwable e) {
            exception = e;
            
            // 记录异常
            if (logRecord.logException()) {
                com.airp.common.utils.LogUtils.logError(className, methodName,
                        e instanceof Exception ? (Exception) e : new Exception(e), 
                        args);
            }
            
            throw e;
            
        } finally {
            // 计算执行时间
            long executionTime = System.currentTimeMillis() - startTime;
            
            // 记录方法退出
            if (exception == null) {
                if (logRecord.logResult()) {
                    com.airp.common.utils.LogUtils.logMethodExit(className, methodName, result, executionTime);
                } else {
                    com.airp.common.utils.LogUtils.logMethodExit(className, methodName, "[RESULT_NOT_LOGGED]", executionTime);
                }
                
                // 慢查询检测
                if (logRecord.slowThreshold() > 0 && executionTime > logRecord.slowThreshold()) {
                    Logger methodLogger = LoggerFactory.getLogger(className);
                    methodLogger.warn("SLOW METHOD DETECTED: {}.{} took {}ms (threshold: {}ms) | TraceId: {}", 
                            className, methodName, executionTime, logRecord.slowThreshold(), com.airp.common.utils.LogUtils.getTraceId());
                }
            }
        }
    }
    
    /**
     * 过滤参数（移除忽略的参数）
     * 
     * @param args 原始参数数组
     * @param ignoreIndexes 忽略的索引数组
     * @return 过滤后的参数数组
     */
    private Object[] filterParams(Object[] args, int[] ignoreIndexes) {
        if (args == null || args.length == 0) {
            return args;
        }
        
        if (ignoreIndexes == null || ignoreIndexes.length == 0) {
            return args;
        }
        
        // 转换为List以便操作
        List<Object> argList = new ArrayList<>(Arrays.asList(args));
        
        // 从大到小排序索引，避免删除时索引错位
        Arrays.sort(ignoreIndexes);
        for (int i = ignoreIndexes.length - 1; i >= 0; i--) {
            int index = ignoreIndexes[i];
            if (index >= 0 && index < argList.size()) {
                argList.set(index, "[IGNORED]");
            }
        }
        
        return argList.toArray();
    }
}





















