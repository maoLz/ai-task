package com.alc.workflow.controller;

import com.alc.common.R;
import com.alc.model.flow.FlowNode;
import com.alc.workflow.dto.FlowNodeRequest;
import com.alc.workflow.service.FlowNodeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/flow-nodes")
@RequiredArgsConstructor
public class FlowNodeController {

    private final FlowNodeService flowNodeService;

    @PostMapping
    public R<FlowNode> create(@RequestBody FlowNode flowNode) {
        return R.ok(flowNodeService.create(flowNode));
    }

    @PostMapping("/last")
    public R<FlowNode> addLastNode(@RequestBody FlowNodeRequest request){
        return R.ok(flowNodeService.addLastNode(request));
    }

    @GetMapping
    public R<List<FlowNode>> list() {
        return R.ok(flowNodeService.getAll());
    }

    @GetMapping("/{id}")
    public R<FlowNode> get(@PathVariable Long id) {
        return R.ok(flowNodeService.getById(id));
    }

    @GetMapping("/flow/{flowId}")
    public R<List<FlowNode>> getByFlowId(@PathVariable Long flowId) {
        return R.ok(flowNodeService.getByFlowId(flowId));
    }

    @PutMapping("/{id}")
    public R<FlowNode> update(@PathVariable Long id, @RequestBody FlowNode flowNode) {
        return R.ok(flowNodeService.update(id, flowNode));
    }

    @DeleteMapping("/{id}")
    public R<String> delete(@PathVariable Long id) {
        flowNodeService.delete(id);
        return R.ok("FlowNode deleted successfully");
    }

    @DeleteMapping("/flow/{flowId}")
    public R<String> deleteByFlowId(@PathVariable Long flowId) {
        flowNodeService.deleteByFlowId(flowId);
        return R.ok("FlowNodes deleted successfully");
    }
}
