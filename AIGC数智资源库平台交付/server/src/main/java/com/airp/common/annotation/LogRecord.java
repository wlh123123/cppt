package com.airp.common.annotation;

import java.lang.annotation.*;

/**
 * 日志记录注解
 * 
 * <p>用于标记需要自动记录日志的方法</p>
 * <p>自动记录：方法入口、参数、返回值、执行时间、异常等信息</p>
 * 
 * <p>使用示例：</p>
 * <pre>
 * {@code @LogRecord}(value = "用户登录", logParams = true, logResult = true)
 * public User login(String username, String password) {
 *     // ...
 * }
 * </pre>
 *
 * @author airp
 * @version 1.0
 * @since 2025-10-09
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LogRecord {
    
    /**
     * 操作描述
     * 
     * @return 操作描述
     */
    String value() default "";
    
    /**
     * 是否记录方法参数
     * 
     * @return true-记录参数，false-不记录
     */
    boolean logParams() default true;
    
    /**
     * 是否记录返回结果
     * 
     * @return true-记录结果，false-不记录
     */
    boolean logResult() default true;
    
    /**
     * 是否记录异常信息
     * 
     * @return true-记录异常，false-不记录
     */
    boolean logException() default true;
    
    /**
     * 是否记录执行时间
     * 
     * @return true-记录执行时间，false-不记录
     */
    boolean logExecutionTime() default true;
    
    /**
     * 慢查询阈值（毫秒）
     * 超过此阈值的方法执行会记录WARN级别日志
     * 
     * @return 阈值（毫秒），0表示不检查
     */
    long slowThreshold() default 3000L;
    
    /**
     * 业务类型
     * 用于分类统计不同业务的日志
     * 
     * @return 业务类型
     */
    String bizType() default "";
    
    /**
     * 是否忽略特定参数（按参数索引）
     * 例如：ignoreParamIndexes = {0, 2} 表示忽略第1个和第3个参数
     * 
     * @return 忽略的参数索引数组
     */
    int[] ignoreParamIndexes() default {};
}





















