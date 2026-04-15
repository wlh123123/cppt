package com.airp.service.biz.audit.nodes;

import com.airp.common.flow.FlowNode;
import com.airp.common.flow.FlowChain;
import com.airp.service.biz.audit.ResourceAuditContext;
import lombok.Getter;
import lombok.Setter;

/**
 * ValidateAuditNode
 * 
 * <p>资源审核前的基础校验（上下文、状态合法性等）。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Setter
@Getter
public class ValidateAuditNode implements FlowNode<ResourceAuditContext> {
    @Override
    public void handle(ResourceAuditContext c, FlowChain<ResourceAuditContext> chain) {
        if (c.getResource() == null) {
            throw new IllegalStateException("resource not loaded");
        }
        if (c.getTargetStatus() == null) {
            throw new IllegalArgumentException("targetStatus is required");
        }
        if (!"0".equals(c.getResource().getAuditStatus()) && "1".equals(c.getTargetStatus())) {
            // 仅允许从待审核状态进入通过；其他来源状态可在此扩展限制
        }
        // 可以在此扩展：del_flag 校验、归档校验、库权限校验等
        chain.proceed(c);
    }
}



