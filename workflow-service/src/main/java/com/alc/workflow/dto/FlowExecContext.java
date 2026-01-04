package com.alc.workflow.dto;


import com.alc.model.flow.Flow;
import com.alc.model.flow.FlowEdge;
import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.NodeExecutorRecord;
import com.alc.workflow.engine.exec.NodeExecutor;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/3
 */
@Data
public class FlowExecContext {

    private FlowExecRequest request;

    private Flow flow;

    private FlowInstance flowInstance;

    private List<FlowNode> nodes;

    private List<FlowEdge> edges;

    private Map<String, FlowNode> nodeMap;

    private List<NodeExecutorRecord> execRecords;

    private NodeExecutorRecord currentRecord;

    private FlowNode currentNode;

    private boolean isEnd = false;

}
