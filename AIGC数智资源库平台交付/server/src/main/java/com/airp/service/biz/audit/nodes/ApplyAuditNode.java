package com.airp.service.biz.audit.nodes;

import com.airp.common.flow.FlowNode;
import com.airp.common.flow.FlowChain;
import com.airp.mapper.AirpResourceMapper;
import com.airp.model.entity.resource.AirpResource;
import com.airp.service.biz.audit.ResourceAuditContext;
import lombok.Getter;
import lombok.Setter;

/**
 * ApplyAuditNode
 * 
 * <p>将审核状态与审核人、时间等信息落库。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Setter
@Getter
public class ApplyAuditNode implements FlowNode<ResourceAuditContext> {
    /** 资源数据访问对象 */
    private final AirpResourceMapper mapper;

    public ApplyAuditNode(AirpResourceMapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void handle(ResourceAuditContext c, FlowChain<ResourceAuditContext> chain) {
        AirpResource patch = new AirpResource();
        patch.setResourceId(c.getResourceId());
        patch.setAuditStatus(c.getTargetStatus());
        patch.setAuditBy(c.getAuditBy());
        patch.setAuditUser(c.getAuditUser());
        patch.setAuditRemark(c.getAuditRemark());
        patch.setAuditTime(c.getNow());
        mapper.updateAirpResource(patch);
        // 末节点通常不再推进，但允许保留以便追加节点
    }
}



