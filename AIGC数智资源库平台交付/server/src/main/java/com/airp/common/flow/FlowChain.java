package com.airp.common.flow;

/**
 * FlowChain
 * 
 * <p>责任链推进控制器</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
public interface FlowChain<C> {
    /**
     * 推进到下一个节点。
     *
     * @param context 流程上下文
     */
    void proceed(C context);
}

