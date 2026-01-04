package com.alc.workflow.controller;

import com.alc.common.R;
import com.alc.workflow.dto.FlowDefinitionDTO;
import com.alc.workflow.service.FlowService;
import com.alc.workflow.service.FlowInstanceService;
import org.springframework.web.bind.annotation.*;
import com.alc.model.flow.Flow;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RestController
@RequestMapping("/flows")
@RequiredArgsConstructor
public class FlowController {

    private final FlowService flowService;
    private final FlowInstanceService flowInstanceService;

    @PostMapping
    public R<Flow> create(@RequestBody FlowDefinitionDTO dto) {
        return R.ok(flowService.createDraft(dto));
    }

    @GetMapping
    public R<List<Flow>> list() {
        return R.ok(flowService.findAll());
    }

    @PutMapping("/{id}")
    public R<Flow> update(@PathVariable Long id, @RequestBody FlowDefinitionDTO dto) {
        return R.ok(flowService.updateDraft(id, dto));
    }

    @DeleteMapping("/{id}")
    public R<String> delete(@PathVariable Long id) {
        flowService.delete(id);
        return R.ok("Flow deleted successfully");
    }


    @GetMapping("/{id}")
    public R<Flow> get(@PathVariable Long id) {
        return R.ok(flowService.getById(id));
    }

    @PostMapping("/{id}/publish")
    public R<Flow> publish(@PathVariable Long id) {
        return R.ok(flowService.publish(id));
    }

    @GetMapping("/{flowId}/latest-instance-input")
    public R<String> getLatestInstanceInput(@PathVariable Long flowId) {
        com.alc.model.flow.FlowInstance latestInstance = flowInstanceService.getLatestByFlowId(flowId);
        if (latestInstance != null) {
            return R.ok(latestInstance.getInput());
        } else {
            return R.error("No instances found for flow ID: " + flowId);
        }
    }
}
