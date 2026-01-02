package com.alc.workflow.controller;

import com.alc.workflow.engine.FlowEngine;
import com.alc.model.flow.FlowInstance;
import com.alc.workflow.engine.util.HttpNodeConfigAnalyzer;
import com.alibaba.fastjson2.JSON;
import lombok.Getter;
import lombok.Setter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/flows")
@RequiredArgsConstructor
public class FlowRunController {

    private final FlowEngine flowEngine;

    /**
     * 启动流程实例（最简同步执行）。
     */
    @PostMapping("/{flowId}/start")
    public FlowInstance start(@PathVariable Long flowId, @RequestBody StartFlowRequest req) {
        return flowEngine.start(flowId, req.getBusinessKey(), req.getContext());
    }


    @PostMapping("/{flowId}/preCheck")
    public FlowInstance preCheck(@PathVariable Long flowId, @RequestBody StartFlowRequest req) {
        return flowEngine.preCheck(flowId, req.getBusinessKey(), req.getContext());
    }


    @Getter
    @Setter
    public static class StartFlowRequest {
        private String businessKey;
        /** JSON字符串 */
        private String context;
    }
}
