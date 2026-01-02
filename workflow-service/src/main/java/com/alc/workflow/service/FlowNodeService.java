package com.alc.workflow.service;

import com.alc.model.flow.ExecutorType;
import com.alc.model.flow.Flow;
import com.alc.model.flow.FlowEdge;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.NodeType;
import com.alc.workflow.dto.FlowNodeRequest;
import com.alc.workflow.engine.util.HttpNodeConfigAnalyzer;
import com.alc.workflow.repository.FlowEdgeRepository;
import com.alc.workflow.repository.FlowNodeRepository;
import com.alc.workflow.repository.FlowRepository;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static com.alc.workflow.engine.FlowEngineImpl.pickNext;

@Service
@RequiredArgsConstructor
public class FlowNodeService {

    private final FlowNodeRepository flowNodeRepository;

    private final FlowRepository flowRepository;
    private final FlowEdgeRepository flowEdgeRepository;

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
        flowNode = flowNodeRepository.save(flowNode);
        analyze(flowNode.getFlowId());
        return flowNode;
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
        flowNode = flowNodeRepository.save(flowNode);
        analyze(flowNode.getFlowId());
        return flowNode;
    }

    @Transactional
    public void delete(Long id) {
        if (!flowNodeRepository.existsById(id)) {
            throw new IllegalArgumentException("FlowNode not found with id: " + id);
        }
        FlowNode flowNode = getById(id);
        Long flowId = flowNode.getFlowId();
        flowNodeRepository.deleteById(id);
        analyze(flowId);

    }

    @Transactional
    public void deleteByFlowId(Long flowId) {
        //flowNodeRepository.deleteByFlowId(flowId);
    }


    public void analyze(Long flowId) {

        HttpNodeConfigAnalyzer.Result result = new HttpNodeConfigAnalyzer.Result();
        Flow flow = flowRepository.findById(flowId)
                .orElseThrow(() -> new IllegalArgumentException("Flow not found: " + flowId));
        List<FlowNode> nodes = flowNodeRepository.findByFlowId(flow.getId());
        List<FlowEdge> edges = flowEdgeRepository.findByFlowId(flow.getId());

        Map<String, FlowNode> nodeByKey = nodes.stream()
                .collect(Collectors.toMap(FlowNode::getNodeKey, n -> n));
        FlowNode current = nodes.stream()
                .filter(n -> n.getNodeType() == NodeType.START)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("START node not found"));

        Set<String> visited = new HashSet<>();
        while (true) {
            if (!visited.add(current.getNodeKey())) {
                throw new IllegalStateException("Circular reference detected");
            }
            if(current.getExecutorType() == ExecutorType.HTTP){
                String config = current.getConfig();
                HttpNodeConfigAnalyzer.analyze(current.getNodeKey(), config, result);
            };
            if (current.getNodeType() == NodeType.END) {
                break;
            }
            FlowNode next = pickNext(current, edges, nodeByKey);
            if (next == null) {
                break;
            }
            current = next;
        }
        List<String> string = result.getContext();
        List<String> output = result.getOutput().stream().map(HttpNodeConfigAnalyzer.OutputVar::getKey).toList();
        JSONObject emptyConxtConfig = new JSONObject();
        for (String s : string) {
            if (!output.contains(s)) {
                emptyConxtConfig.put(s, "");
            }
        }
        flow.setContextConfig(JSON.toJSONString(emptyConxtConfig));
    }

    public FlowNode addLastNode(FlowNodeRequest request) {
        Flow flow = flowRepository.findById(request.getFlowId()).orElseThrow(() -> new IllegalArgumentException("Flow not found: " + request.getFlowId()));
        List<FlowNode> flowNodes = flowNodeRepository.findByFlowId(request.getFlowId());

        FlowNode lastNode = flowNodes.stream().filter(n -> n.getNodeType() == NodeType.END).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No END node found in flow: " + request.getFlowId()));
        FlowEdge edge = flowEdgeRepository.findByFlowIdAndToNodeId(request.getFlowId(), lastNode.getId())
                .orElseThrow(() -> new IllegalArgumentException("No edge found from node: " + lastNode.getId()));
        FlowNode lastBusinessNode = flowNodeRepository.findById(edge.getFromNodeId())
                .orElseThrow(() -> new IllegalArgumentException("No node found with id: " + edge.getFromNodeId()));
        FlowNode newNode = new FlowNode();
        newNode.setFlowId(request.getFlowId());
        newNode.setNodeKey(request.getNodeKey());
        newNode.setNodeName(request.getNodeName());
        newNode.setNodeType(request.getNodeType());
        newNode.setExecutorType(request.getExecutorType());
        newNode.setConfig(request.getConfig());
        newNode.setPositionX(0);
        newNode.setPositionY(0);
        newNode = flowNodeRepository.save(newNode);

        FlowEdge newEdgeFromBusiness = new FlowEdge();
        newEdgeFromBusiness.setFlowId(request.getFlowId());
        newEdgeFromBusiness.setFromNodeId(lastBusinessNode.getId());
        newEdgeFromBusiness.setToNodeId(newNode.getId());
        newEdgeFromBusiness.setSourceNodeKey(lastBusinessNode.getNodeKey());
        newEdgeFromBusiness.setTargetNodeKey(newNode.getNodeKey());
        flowEdgeRepository.save(newEdgeFromBusiness);
        FlowEdge newEdgeToEnd = new FlowEdge();
        newEdgeToEnd.setFlowId(request.getFlowId());
        newEdgeToEnd.setFromNodeId(newNode.getId());
        newEdgeToEnd.setToNodeId(lastNode.getId());
        newEdgeToEnd.setSourceNodeKey(newNode.getNodeKey());
        newEdgeToEnd.setTargetNodeKey(lastNode.getNodeKey());
        flowEdgeRepository.save(newEdgeToEnd);
        flowEdgeRepository.delete(edge);
        analyze(request.getFlowId());
        return newNode;

    }

}
