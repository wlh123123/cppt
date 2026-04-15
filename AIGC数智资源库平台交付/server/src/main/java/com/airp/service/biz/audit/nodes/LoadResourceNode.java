package com.airp.service.biz.audit.nodes;

import com.airp.common.flow.FlowNode;
import com.airp.common.flow.FlowChain;
import com.airp.mapper.AirpResourceMapper;
import com.airp.model.entity.resource.AirpResource;
import com.airp.service.biz.audit.ResourceAuditContext;
import lombok.Getter;
import lombok.Setter;

/**
 * LoadResourceNode
 * 
 * <p>根据上下文中的资源ID加载资源实体并写回上下文。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Setter
@Getter
public class LoadResourceNode implements FlowNode<ResourceAuditContext> {
    /** 资源数据访问对象 */
    private final AirpResourceMapper resourceMapper;

    public LoadResourceNode(AirpResourceMapper resourceMapper) {
        this.resourceMapper = resourceMapper;
    }

    @Override
    public void handle(ResourceAuditContext context, FlowChain<ResourceAuditContext> chain) {
        AirpResource r = resourceMapper.selectAirpResourceByResourceId(context.getResourceId());
        if (r == null) {
            throw new IllegalArgumentException("Resource not found: " + context.getResourceId());
        }
        context.setResource(r);
        chain.proceed(context);
    }
}



