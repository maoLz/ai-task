package com.alc.workflow.engine;

import com.alc.model.flow.FlowInstance;

public interface FlowEngine {

    FlowInstance start(Long flowId, String businessKey, String contextJson);

    FlowInstance preCheck(Long flowId, String businessKey, String contextJson);
    FlowInstance run(FlowInstance flowInstance);

}
