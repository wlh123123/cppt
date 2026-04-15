package com.airp.common.aop;

import java.lang.annotation.*;

/**
 * 行为日志注解
 *
 * <p>记录资源库的最近操作</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025-08-01
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ActivityLog {
    String action();
    String targetType();
    String targetIdSpEL() default "";
    String titleSpEL() default "";
    String detailSpEL() default "";
}










































