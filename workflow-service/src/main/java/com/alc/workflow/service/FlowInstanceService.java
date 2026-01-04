package com.alc.workflow.service;

import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowInstanceStatus;
import com.alc.workflow.repository.NodeExecutorRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FlowInstanceService {

    private final com.alc.workflow.repository.FlowInstanceRepository flowInstanceRepository;
    private final com.alc.workflow.engine.FlowEngine flowEngine;
    private final NodeExecutorRecordRepository nodeExecutorRecordRepository;

    public FlowInstance getById(Long id) {
        return flowInstanceRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("FlowInstance not found with id: " + id));
    }

    public List<FlowInstance> getAll() {
        return flowInstanceRepository.findAll();
    }

    public List<FlowInstance> getByFlowId(Long flowId) {
        return flowInstanceRepository.findByFlowId(flowId);
    }

    public FlowInstance getLatestByFlowId(Long flowId) {
        return flowInstanceRepository.findTopByFlowIdOrderByCreateDateDesc(flowId)
                .orElse(null);
    }

    public List<FlowInstance> getByStatus(FlowInstanceStatus status) {
        return flowInstanceRepository.findByStatus(status);
    }

    public List<FlowInstance> getByBusinessKey(String businessKey) {
        return flowInstanceRepository.findByBusinessKey(businessKey);
    }

    @Transactional
    public FlowInstance create(FlowInstance flowInstance) {
        return flowInstanceRepository.save(flowInstance);
    }

    @Transactional
    public FlowInstance update(Long id, FlowInstance flowInstanceDetails) {
        FlowInstance flowInstance = getById(id);

        flowInstance.setFlowId(flowInstanceDetails.getFlowId());
        flowInstance.setFlowVersion(flowInstanceDetails.getFlowVersion());
        flowInstance.setBusinessKey(flowInstanceDetails.getBusinessKey());
        flowInstance.setStatus(flowInstanceDetails.getStatus());
        flowInstance.setStartTime(flowInstanceDetails.getStartTime());
        flowInstance.setEndTime(flowInstanceDetails.getEndTime());
        flowInstance.setContext(flowInstanceDetails.getContext());

        return flowInstanceRepository.save(flowInstance);
    }

    @Transactional
    public void delete(Long id) {
        if (!flowInstanceRepository.existsById(id)) {
            throw new IllegalArgumentException("FlowInstance not found with id: " + id);
        }
        flowInstanceRepository.deleteById(id);
    }

    /**
     * 删除某个流程的所有实例包含以及nodeExecutorRecord
     *
     * @param flowId
     */
    @Transactional
    public void deleteByFlowId(Long flowId) {
        // 然后删除流程实例
        flowInstanceRepository.deleteByFlowId(flowId);

        // 首先删除与这些流程实例相关的nodeExecutorRecord记录
        // 假设有NodeExecutorRecordService来处理相关记录的删除
        // 这里需要获取所有相关的流程实例ID，然后删除对应的nodeExecutorRecord

        List<FlowInstance> flowInstances = getByFlowId(flowId);
        for (FlowInstance instance : flowInstances) {
            // 如果存在NodeExecutorRecord相关的service，应在这里调用删除方法
            nodeExecutorRecordRepository.deleteByFlowInstanceId(instance.getId());
        }

    }


}
