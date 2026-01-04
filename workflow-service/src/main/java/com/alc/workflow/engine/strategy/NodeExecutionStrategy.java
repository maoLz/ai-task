package com.alc.workflow.engine.strategy;

import com.alc.model.flow.Flow;
import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.FlowOperationType;
import com.alc.workflow.dto.FlowExecContext;
import com.alc.workflow.dto.FlowExecRequest;

public interface NodeExecutionStrategy {

    FlowOperationType getOperationType();

    FlowExecContext prepareContext(FlowExecRequest request);

    FlowInstance loadInstance(FlowExecContext context);

    FlowNode loadCurrentNode(FlowExecContext context);
}
