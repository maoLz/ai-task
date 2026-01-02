package com.alc.workflow.dto;

import com.alc.model.flow.NodeType;
import com.alc.model.flow.ExecutorType;
import lombok.*;

@Getter
@Setter
public class NodeDTO {

    private String nodeKey;

    private NodeType nodeType;

    private ExecutorType executorType;

    private String config;
}
