package com.airp.service.biz.audit;

import com.airp.model.entity.resource.AirpResource;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * ResourceAuditContext
 * 
 * <p>资源审核流程上下文，贯穿各个流程节点，用于在节点之间传递资源与审核参数。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Setter
@Getter
public class ResourceAuditContext {
    /**
     * 目标资源ID
     */
    private Long resourceId;

    /**
     * 审核目标状态（0: 待审核, 1: 通过, 2: 拒绝）
     */
    private String targetStatus;

    /**
     * 审核人标识（用户名或ID，取决于当前系统字段约定）
     */
    private String auditBy;

    /**
     * 审核备注（可选）
     */
    private String auditRemark;

    /**
     * 审核人用户名（与 auditBy 区分：auditBy 存ID，auditUser 存username）
     */
    private String auditUser;

    /**
     * 已加载的资源实体（由装载节点填充）
     */
    private AirpResource resource;

    /**
     * 当前时间（默认初始化为构造时的时间，可在单测中覆写）
     */
    private Date now = new Date();
}




