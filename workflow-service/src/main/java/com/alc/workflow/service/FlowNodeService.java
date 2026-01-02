package com.alc.workflow.service;

import com.alc.model.flow.FlowNode;
import com.alc.workflow.repository.FlowNodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlowNodeService {

    private final FlowNodeRepository flowNodeRepository;

    public FlowNode getById(Long id) {
        return flowNodeRepository.findById(id).orElseThrow(() -> 
            new IllegalArgumentException("FlowNode not found with id: " + id));
    }

    public List<FlowNode> getByFlowId(Long flowId) {
        return flowNodeRepository.findByFlowId(flowId);
    }

    public List<FlowNode> getAll() {
        return flowNodeRepository.findAll();
    }

    @Transactional
    public FlowNode create(FlowNode flowNode) {
        return flowNodeRepository.save(flowNode);
    }

    @Transactional
    public FlowNode update(Long id, FlowNode flowNodeDetails) {
        FlowNode flowNode = getById(id);
        
        flowNode.setFlowId(flowNodeDetails.getFlowId());
        flowNode.setNodeKey(flowNodeDetails.getNodeKey());
        flowNode.setNodeName(flowNodeDetails.getNodeName());
        flowNode.setNodeType(flowNodeDetails.getNodeType());
        flowNode.setExecutorType(flowNodeDetails.getExecutorType());
        flowNode.setConfig(flowNodeDetails.getConfig());
        flowNode.setPositionX(flowNodeDetails.getPositionX());
        flowNode.setPositionY(flowNodeDetails.getPositionY());
        flowNode.setSortNo(flowNodeDetails.getSortNo());

        return flowNodeRepository.save(flowNode);
    }

    @Transactional
    public void delete(Long id) {
        if (!flowNodeRepository.existsById(id)) {
            throw new IllegalArgumentException("FlowNode not found with id: " + id);
        }
        flowNodeRepository.deleteById(id);
    }

    @Transactional
    public void deleteByFlowId(Long flowId) {
        flowNodeRepository.deleteByFlowId(flowId);
    }
}