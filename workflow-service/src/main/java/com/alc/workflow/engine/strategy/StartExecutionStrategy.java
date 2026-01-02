package com.alc.workflow.engine.strategy;

import com.alc.model.flow.FlowOperationType;

public class StartExecutionStrategy implements NodeExecutionStrategy {

    @Override
    public boolean shouldExecuteTask() {
        return true;
    }

    @Override
    public boolean shouldMergeContext() {
        return true;
    }

    @Override
    public boolean shouldCreateRecord() {
        return true;
    }

    @Override
    public FlowOperationType getOperationType() {
        return FlowOperationType.START;
    }
}
