package com.alc.workflow.controller;

import com.alc.common.R;
import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowInstanceStatus;
import com.alc.workflow.service.FlowInstanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/flow-instances")
@RequiredArgsConstructor
public class FlowInstanceController {

    private final FlowInstanceService flowInstanceService;

    @PostMapping
    public R<FlowInstance> create(@RequestBody FlowInstance flowInstance) {
        return R.ok(flowInstanceService.create(flowInstance));
    }

    @GetMapping
    public R<List<FlowInstance>> list() {
        return R.ok(flowInstanceService.getAll());
    }

    @GetMapping("/{id}")
    public R<FlowInstance> get(@PathVariable Long id) {
        return R.ok(flowInstanceService.getById(id));
    }

    @GetMapping("/flow/{flowId}")
    public R<List<FlowInstance>> getByFlowId(@PathVariable Long flowId) {
        return R.ok(flowInstanceService.getByFlowId(flowId));
    }


    @DeleteMapping("/flow/{flowId}")
    public R<String> deleteByFlowId(@PathVariable Long flowId) {
        flowInstanceService.deleteByFlowId(flowId);
        return R.ok("FlowInstances and related records deleted successfully");
    }

    @GetMapping("/status/{status}")
    public R<List<FlowInstance>> getByStatus(@PathVariable String status) {
        FlowInstanceStatus statusEnum = FlowInstanceStatus.valueOf(status.toUpperCase());
        return R.ok(flowInstanceService.getByStatus(statusEnum));
    }

    @GetMapping("/business/{businessKey}")
    public R<List<FlowInstance>> getByBusinessKey(@PathVariable String businessKey) {
        return R.ok(flowInstanceService.getByBusinessKey(businessKey));
    }

    @PutMapping("/{id}")
    public R<FlowInstance> update(@PathVariable Long id, @RequestBody FlowInstance flowInstance) {
        return R.ok(flowInstanceService.update(id, flowInstance));
    }

    @DeleteMapping("/{id}")
    public R<String> delete(@PathVariable Long id) {
        flowInstanceService.delete(id);
        return R.ok("FlowInstance deleted successfully");
    }

 /*   @PostMapping("/run/{id}")
    public R<FlowInstance> run(@PathVariable Long id) {
        return R.ok(flowInstanceService.run(flowInstanceService.getById(id)));
    }*/
}
