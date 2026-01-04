package com.alc.workflow.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/4
 */
@Data
public class HumanInfoResponse {

    private Long flowInstanceId;

    private Long nodeId;

    private List<String> formSchema;

    private List<NextNode> options;


    @Data
    public static class NextNode {
        private String nodeKey;

        private String label;
    }
}
