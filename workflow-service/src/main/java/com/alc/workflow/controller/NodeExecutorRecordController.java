package com.alc.workflow.controller;

import com.alc.common.R;
import com.alc.model.flow.NodeExecutorRecord;
import com.alc.model.flow.ExecutorStatus;
import com.alc.workflow.dto.HumanInfoResponse;
import com.alc.workflow.service.NodeExecutorRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/node-executor-records")
@RequiredArgsConstructor
public class NodeExecutorRecordController {

    private final NodeExecutorRecordService nodeExecutorRecordService;

    @PostMapping
    public R<NodeExecutorRecord> create(@RequestBody NodeExecutorRecord nodeExecutorRecord) {
        return R.ok(nodeExecutorRecordService.create(nodeExecutorRecord));
    }

    @PostMapping("/re-execute/{id}")
    public R<String> reExecute(@PathVariable Long id) {
        try {
            nodeExecutorRecordService.reExecute(id);
            return R.ok("NodeExecutorRecord re-executed successfully");
        } catch (Exception e) {
            return R.fail("NodeExecutorRecord re-execution failed: " + e.getMessage());
        }
    }

    @GetMapping
    public R<List<NodeExecutorRecord>> list() {
        return R.ok(nodeExecutorRecordService.getAll());
    }

    @GetMapping("/{id}")
    public R<NodeExecutorRecord> get(@PathVariable Long id) {
        return R.ok(nodeExecutorRecordService.getById(id));
    }

    @GetMapping("/humanInfo/{id}")
    public R<HumanInfoResponse> getHumanInfo(@PathVariable Long id) {
        return R.ok(nodeExecutorRecordService.getHumanInfo(id));
    }

    @GetMapping("/flow-instance/{flowInstanceId}")
    public R<List<NodeExecutorRecord>> getByFlowInstanceId(@PathVariable Long flowInstanceId) {
        return R.ok(nodeExecutorRecordService.getByFlowInstanceId(flowInstanceId));
    }

    @GetMapping("/flow-instance/{flowInstanceId}/status/{status}")
    public R<List<NodeExecutorRecord>> getByFlowInstanceIdAndStatus(@PathVariable Long flowInstanceId, @PathVariable String status) {
        ExecutorStatus statusEnum = ExecutorStatus.valueOf(status.toUpperCase());
        return R.ok(nodeExecutorRecordService.getByFlowInstanceIdAndStatus(flowInstanceId, statusEnum));
    }

    @PutMapping("/{id}")
    public R<NodeExecutorRecord> update(@PathVariable Long id, @RequestBody NodeExecutorRecord nodeExecutorRecord) {
        return R.ok(nodeExecutorRecordService.update(id, nodeExecutorRecord));
    }



    @DeleteMapping("/{id}")
    public R<String> delete(@PathVariable Long id) {
        nodeExecutorRecordService.delete(id);
        return R.ok("NodeExecutorRecord deleted successfully");
    }

    @DeleteMapping("/flow-instance/{flowInstanceId}")
    public R<String> deleteByFlowInstanceId(@PathVariable Long flowInstanceId) {
        nodeExecutorRecordService.deleteByFlowInstanceId(flowInstanceId);
        return R.ok("NodeExecutorRecords deleted successfully by flowInstanceId");
    }
}
