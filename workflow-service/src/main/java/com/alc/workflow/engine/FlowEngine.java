package com.alc.workflow.engine;

import com.alc.model.flow.FlowInstance;

public interface FlowEngine {

    /**
     * 启动一次流程实例（同步执行最简版）。
     * @param flowId 流程定义ID（flow表）
     * @param businessKey 业务键（例如订单号）
     * @param contextJson 初始上下文（JSON字符串，可为null）
     */
    FlowInstance start(Long flowId, String businessKey, String contextJson);
}
