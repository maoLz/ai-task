package com.alc.workflow.dto;


import com.alc.model.flow.ExecutorType;
import com.alc.model.flow.NodeType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/2
 */
@Data
public class FlowNodeRequest {

    private Long flowId;

    private String nodeKey;

    private String nodeName;

    private NodeType nodeType;

    private ExecutorType executorType;

    private String config;

}
