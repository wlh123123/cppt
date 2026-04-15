package com.airp.common.aop;

import com.airp.common.utils.SecurityUtils;
import com.airp.model.entity.AirpActivityLog;
import com.airp.service.biz.system.ActivityLogService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * 行为日志aop
 *
 * <p>实现记录资源库的最近操作</p>
 *
 * @author Adam_
 * @version 1.0
 * @since 2025-08-01
 */
@Aspect
@Component
public class ActivityLogAspect {

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired(required = false)
    private HttpServletRequest request;

    private final SpelExpressionParser parser = new SpelExpressionParser();

    @Pointcut("@annotation(activityLog)")
    public void logPointcut(ActivityLog activityLog) {}

    @AfterReturning(pointcut = "logPointcut(activityLog)", returning = "ret")
    public void afterReturning(JoinPoint joinPoint, ActivityLog activityLog, Object ret) {
        try {
            EvaluationContext ctx = new StandardEvaluationContext();
            Object[] args = joinPoint.getArgs();
            for (int i = 0; i < args.length; i++) {
                ctx.setVariable("p" + i, args[i]);
            }
            // expose return value for SpEL
            ctx.setVariable("ret", ret);

            Long userId = SecurityUtils.getUserId();
            String userName = SecurityUtils.getUsername();
            String ip = request != null ? request.getRemoteAddr() : null;
            String ua = request != null ? request.getHeader("User-Agent") : null;

            AirpActivityLog log = new AirpActivityLog();
            log.setUserId(userId);
            log.setUserName(userName);
            log.setAction(activityLog.action());
            log.setTargetType(activityLog.targetType());

            if (!activityLog.targetIdSpEL().isEmpty()) {
                Object v = parser.parseExpression(activityLog.targetIdSpEL()).getValue(ctx);
                if (v instanceof Number) {
                    log.setTargetId(((Number) v).longValue());
                } else if (v != null) {
                    try { log.setTargetId(Long.parseLong(v.toString())); } catch (Exception ignore) {}
                }
            }
            if (!activityLog.titleSpEL().isEmpty()) {
                Object v = parser.parseExpression(activityLog.titleSpEL()).getValue(ctx);
                log.setTitle(v != null ? v.toString() : null);
            }
            if (!activityLog.detailSpEL().isEmpty()) {
                Object v = parser.parseExpression(activityLog.detailSpEL()).getValue(ctx);
                log.setDetail(v != null ? v.toString() : null);
            }

            log.setIp(ip);
            log.setUserAgent(ua);
            activityLogService.logAsync(log);
        } catch (Exception ignored) {
        }
    }
}


