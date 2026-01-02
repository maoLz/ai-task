package com.alc.workflow.service;

import com.alc.model.flow.NodeExecutorRecord;
import com.alc.model.flow.ExecutorStatus;
import com.alc.workflow.repository.NodeExecutorRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NodeExecutorRecordService {

    private final NodeExecutorRecordRepository nodeExecutorRecordRepository;

    public NodeExecutorRecord getById(Long id) {
        return nodeExecutorRecordRepository.findById(id).orElseThrow(() -> 
            new IllegalArgumentException("NodeExecutorRecord not found with id: " + id));
    }

    public List<NodeExecutorRecord> getAll() {
        return nodeExecutorRecordRepository.findAll();
    }

    public List<NodeExecutorRecord> getByFlowInstanceId(Long flowInstanceId) {
        return nodeExecutorRecordRepository.findByFlowInstanceIdOrderByIdAsc(flowInstanceId);
    }

    public List<NodeExecutorRecord> getByFlowInstanceIdAndStatus(Long flowInstanceId, ExecutorStatus status) {
        List<NodeExecutorRecord> allRecords = getByFlowInstanceId(flowInstanceId);
        return allRecords.stream()
                .filter(record -> record.getStatus() == status)
                .toList();
    }

    @Transactional
    public NodeExecutorRecord create(NodeExecutorRecord nodeExecutorRecord) {
        return nodeExecutorRecordRepository.save(nodeExecutorRecord);
    }

    @Transactional
    public NodeExecutorRecord update(Long id, NodeExecutorRecord nodeExecutorRecordDetails) {
        NodeExecutorRecord nodeExecutorRecord = getById(id);
        
        nodeExecutorRecord.setFlowInstanceId(nodeExecutorRecordDetails.getFlowInstanceId());
        nodeExecutorRecord.setNodeId(nodeExecutorRecordDetails.getNodeId());
        nodeExecutorRecord.setNodeKey(nodeExecutorRecordDetails.getNodeKey());
        nodeExecutorRecord.setStatus(nodeExecutorRecordDetails.getStatus());
        nodeExecutorRecord.setInput(nodeExecutorRecordDetails.getInput());
        nodeExecutorRecord.setOutput(nodeExecutorRecordDetails.getOutput());
        nodeExecutorRecord.setErrorMessage(nodeExecutorRecordDetails.getErrorMessage());
        nodeExecutorRecord.setStartTime(nodeExecutorRecordDetails.getStartTime());
        nodeExecutorRecord.setEndTime(nodeExecutorRecordDetails.getEndTime());
        nodeExecutorRecord.setRetryCount(nodeExecutorRecordDetails.getRetryCount());

        return nodeExecutorRecordRepository.save(nodeExecutorRecord);
    }

    @Transactional
    public void delete(Long id) {
        if (!nodeExecutorRecordRepository.existsById(id)) {
            throw new IllegalArgumentException("NodeExecutorRecord not found with id: " + id);
        }
        nodeExecutorRecordRepository.deleteById(id);
    }
    
    @Transactional
    public void deleteByFlowInstanceId(Long flowInstanceId) {
        List<NodeExecutorRecord> records = getByFlowInstanceId(flowInstanceId);
        nodeExecutorRecordRepository.deleteAll(records);
    }
}