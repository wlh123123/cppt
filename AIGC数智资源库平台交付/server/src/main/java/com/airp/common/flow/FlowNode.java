package com.airp.common.flow;

/**
 * FlowNode
 * 
 * <p>流程中的原子处理单元。每个节点接收并操作同一个上下文对象，
 * 由 {@link FlowEngine} 调度执行。节点可选择调用 {@link FlowChain#proceed(Object)} 以继续后续节点，
 * 从而实现责任链模式；也可以直接返回或抛出异常以中断链路。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 *
 * @param <C> 上下文类型（应为可变对象，供各节点共享信息）
 */
public interface FlowNode<C> {
    /**
     * 执行节点逻辑（责任链模式）。
     * <p>当校验失败或发生异常时，应抛出运行时异常以中断链路；
     * 节点完成本步且允许继续时，应调用 {@code chain.proceed(context)}。</p>
     *
     * @param context 流程上下文
     * @param chain   责任链控制器，用于推进到下一个节点
     */
    void handle(C context, FlowChain<C> chain);
}



