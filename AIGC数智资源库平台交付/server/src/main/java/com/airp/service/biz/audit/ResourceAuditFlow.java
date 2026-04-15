package com.airp.service.biz.audit;

import com.airp.common.flow.FlowEngine;
import com.airp.common.flow.FlowNode;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * ResourceAuditFlow
 * 
 * <p>资源审核流程：基于 {@link FlowEngine} 串联若干审核节点，
 * 完成“加载 → 权限校验 → 业务校验 → 应用变更”等步骤。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Setter
@Getter
public final class ResourceAuditFlow {
    /**
     * 审批流程引擎
     */
    private final FlowEngine<ResourceAuditContext> engine;

    /**
     * 以节点列表构造审批流程
     *
     * @param nodes 审批节点列表（按顺序执行）
     */
    public ResourceAuditFlow(List<FlowNode<ResourceAuditContext>> nodes) {
        this.engine = new FlowEngine<>(nodes);
    }

    /**
     * 执行资源审批流程
     *
     * @param context 审批上下文
     */
    public void process(ResourceAuditContext context) {
        engine.run(context);
    }
}


