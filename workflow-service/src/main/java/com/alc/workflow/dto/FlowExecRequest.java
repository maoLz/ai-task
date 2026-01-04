package com.alc.workflow.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/3
 */
@Data
public class FlowExecRequest {

    private Long flowId;
    private String businessKey;
    private String contextJson;
    private Long instanceId;
    private Map<String, Object> humanParam = new HashMap<>();

}
