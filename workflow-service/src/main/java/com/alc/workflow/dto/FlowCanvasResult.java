package com.alc.workflow.dto;


import com.alc.model.flow.FlowEdge;
import com.alc.model.flow.FlowNode;
import lombok.Data;

import java.util.List;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/31
 */
@Data
public class FlowCanvasResult {

    private Long flowId;

    private List<FlowNode> nodes;

    private List<FlowEdge> edges;


}
