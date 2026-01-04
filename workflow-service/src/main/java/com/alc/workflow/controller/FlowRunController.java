package com.alc.workflow.controller;

import com.alc.workflow.dto.FlowExecRequest;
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
    @PostMapping("/start")
    public FlowInstance start(@RequestBody FlowExecRequest req) {
        return flowEngine.start(req);
    }

    @PostMapping("/continueTask")
    public FlowInstance continueTask(@RequestBody FlowExecRequest req) {
        return flowEngine.continueTask(req);
    }
}
