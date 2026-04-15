package com.airp.common.flow;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * FlowEngine
 * 
 * <p>责任链：主要用于资源审批
 *  每个节点通过chain.proceed(context)到下一个节点；
 * 节点也可选择直接返回或抛出异常从而中断剩余链路。</p>
 *
 * @author airp
 * @version 1.0
 * @since 2025/10/13
 */
@Setter
@Getter
public final class FlowEngine<C> {

    /** 流程节点列表（责任链顺序） */
    private final List<FlowNode<C>> nodes;

    /**
     * 使用指定节点序列构造引擎。
     *
     * @param nodes 按声明顺序依次执行的节点列表
     */
    public FlowEngine(List<FlowNode<C>> nodes) {
        this.nodes = nodes;
    }

    /**
     * 执行流程。
     * <p>当列表为空时直接返回；任一节点抛出的异常会向上抛出并终止流程。</p>
     *
     * @param context 业务上下文
     */
    public void run(C context) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        new RealChain(0).proceed(context);
    }

    private final class RealChain implements FlowChain<C> {
        private final int index;
        RealChain(int index) {
            this.index = index;
        }

        @Override
        public void proceed(C context) {
            if (nodes == null || index >= nodes.size()) {
                return;
            }
            //获得当前流程节点
            FlowNode<C> current = nodes.get(index);
            //获得流程链中下一步处理器
            RealChain next = new RealChain(index + 1);
            //执行当前节点
            current.handle(context, next);
        }
    }
}



