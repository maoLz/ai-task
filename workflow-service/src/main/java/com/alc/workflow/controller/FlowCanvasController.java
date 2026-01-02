package com.alc.workflow.controller;


import com.alc.common.R;
import com.alc.workflow.dto.FlowCanvasRequest;
import com.alc.workflow.dto.FlowCanvasResult;
import com.alc.workflow.service.FlowService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2025/12/31
 */
@RequestMapping("/flow-canvas")
@RestController
@AllArgsConstructor
public class FlowCanvasController {

    private final FlowService flowService;

    @PostMapping("/submit")
    public R<String> submit(@RequestBody FlowCanvasRequest request) {
        flowService.updateCanvas(request);
        return R.ok();
    }

    @GetMapping("/{flowId}")
    public R<FlowCanvasResult> submit(@PathVariable Long flowId) {
        return R.ok(flowService.loadCanvas(flowId));
    }

}
