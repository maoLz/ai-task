package com.alc.workflow.engine.strategy;

import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.FlowOperationType;

public interface NodeExecutionStrategy {

    boolean shouldExecuteTask();

    boolean shouldMergeContext();

    boolean shouldCreateRecord();

    FlowOperationType getOperationType();

    default void preCheck(FlowNode node, FlowInstance instance) {
        // no-op
    }
}
