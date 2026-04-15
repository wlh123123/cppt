package com.airp.model.entity;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

/**
 * AirpActivityLog
 * 
 * <p>行为流水实体，记录用户在系统中的关键操作行为。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Getter
@Setter
@TableName("airp_activity_log")
public class AirpActivityLog {
    /** 主键ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 用户名 */
    private String userName;
    /** 行为动作标识（如：CREATE/UPDATE/DELETE/LOGIN 等） */
    private String action;
    /** 目标对象类型（如：course/resource/catalog 等） */
    private String targetType;
    /** 目标对象主键ID */
    private Long targetId;
    /** 行为标题（简述） */
    private String title;
    /** 行为详情（原始参数、差异、结果等） */
    private String detail;
    /** 资源库类型（当涉及资源操作时记录） */
    private String resourceLibraryType;
    /** 发起请求的IP地址 */
    private String ip;
    /** User-Agent（客户端信息） */
    private String userAgent;
    /** 创建时间（行为发生时间） */
    private Date createTime;
}
















