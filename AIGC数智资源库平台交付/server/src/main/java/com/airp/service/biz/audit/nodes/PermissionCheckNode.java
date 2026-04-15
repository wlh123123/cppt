package com.airp.service.biz.audit.nodes;

import cn.dev33.satoken.stp.StpUtil;
import com.airp.common.flow.FlowNode;
import com.airp.common.flow.FlowChain;
import com.airp.common.utils.SecurityUtils;
import com.airp.model.entity.SysUser;
import com.airp.service.biz.audit.ResourceAuditContext;
import lombok.Getter;
import lombok.Setter;

/**
 * PermissionCheckNode
 * 
 * <p>审核权限策略：
 * 1) 通过/拒绝（1/2）需要具备 RESOURCE_AUDITOR 角色或管理员；
 * 2) 重新提交（0）需要资源属主或 RESOURCE_OWNER 角色或管理员。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Setter
@Getter
public class PermissionCheckNode implements FlowNode<ResourceAuditContext> {
    /** 审核员角色编码 */
    private static final String ROLE_AUDITOR = "RESOURCE_AUDITOR";
    /** 资源属主角色编码 */
    private static final String ROLE_OWNER = "RESOURCE_OWNER";

    @Override
    public void handle(ResourceAuditContext c, FlowChain<ResourceAuditContext> chain) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new SecurityException("Unauthenticated user");
        }

        boolean isAdmin = SysUser.isAdmin(userId);
        boolean hasAuditorRole = safeHasRole(ROLE_AUDITOR);
        boolean hasOwnerRole = safeHasRole(ROLE_OWNER);

        if ("1".equals(c.getTargetStatus()) || "2".equals(c.getTargetStatus())) {
            if (!(isAdmin || hasAuditorRole)) {
                throw new SecurityException("Permission denied: require RESOURCE_AUDITOR role");
            }
            chain.proceed(c);
            return;
        }

        if ("0".equals(c.getTargetStatus())) {
            // Owner can resubmit rejected items; admin/owner-role allowed too
            String creatorIdStr = c.getResource() != null ? c.getResource().getCreateBy() : null;
            boolean isOwner = creatorIdStr != null && creatorIdStr.equals(String.valueOf(userId));
            if (!(isAdmin || hasOwnerRole || isOwner)) {
                throw new SecurityException("Permission denied: only owner can resubmit");
            }
        }
        chain.proceed(c);
    }

    private boolean safeHasRole(String role) {
        try { return StpUtil.hasRole(role); } catch (Exception ignore) { return false; }
    }
}


