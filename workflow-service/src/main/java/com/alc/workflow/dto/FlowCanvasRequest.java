package com.alc.workflow.dto;


import lombok.Data;

import java.util.List;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/31
 */
@Data
public class FlowCanvasRequest {

    private Long flowId;


    private List<NodeRq> nodes;

    private List<EdgeRq> edges;

    @Data
    public  static class NodeRq {

        private Long id;

        private String name;

        private Integer x;

        private Integer y;
    }

    @Data
    public  static class EdgeRq {

        private Long from;

        private Long to;
    }
}
