package com.alc.workflow.engine;

import com.alc.model.flow.FlowInstance;
import com.alc.workflow.dto.FlowExecRequest;

public interface FlowEngine {


    FlowInstance start(FlowExecRequest request);


    FlowInstance continueTask(FlowExecRequest request);
}
