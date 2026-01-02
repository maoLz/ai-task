package com.alc.workflow.service;

import com.alc.model.flow.ExecutorType;
import com.alc.model.flow.Flow;
import com.alc.model.flow.FlowEdge;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.FlowStatus;
import com.alc.model.flow.NodeType;
import com.alc.workflow.dto.FlowCanvasRequest;
import com.alc.workflow.dto.FlowCanvasResult;
import com.alc.workflow.dto.FlowDefinitionDTO;
import com.alc.workflow.repository.FlowEdgeRepository;
import com.alc.workflow.repository.FlowNodeRepository;
import com.alc.workflow.repository.FlowRepository;
import com.alc.workflow.validator.FlowDefinitionValidator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FlowService {

    private final FlowRepository flowRepository;

    private final FlowNodeRepository flowNodeRepository;

    private final FlowEdgeRepository flowEdgeRepository;

    private final FlowDefinitionValidator validator;

    @Transactional
    public Flow createDraft(FlowDefinitionDTO dto) {
        Flow flow = new Flow();
        BeanUtils.copyProperties(dto, flow);
        flow = flowRepository.save(flow);
        FlowNode startNode = new FlowNode();
        Long flowId =  flow.getId();
        startNode.setFlowId(flowId);
        startNode.setNodeKey("start");
        startNode.setNodeName("开始");
        startNode.setNodeType(NodeType.START);
        startNode.setExecutorType(ExecutorType.NONE);
        startNode.setConfig("{}");
        startNode.setPositionX(0);
        startNode.setPositionY(0);
        startNode = flowNodeRepository.save(startNode);
        FlowNode endNode = new FlowNode();
        endNode.setFlowId(flowId);
        endNode.setNodeKey("end");
        endNode.setNodeName("结束");
        endNode.setNodeType(NodeType.END);
        endNode.setExecutorType(ExecutorType.NONE);
        endNode.setConfig("{}");
        endNode.setPositionX(0);
        endNode.setPositionY(0);
        endNode = flowNodeRepository.save(endNode);
        FlowEdge edge = new FlowEdge();
        edge.setFlowId(flowId);
        edge.setSourceNodeKey(startNode.getNodeKey());
        edge.setTargetNodeKey(endNode.getNodeKey());
        edge.setFromNodeId(startNode.getId());
        edge.setToNodeId(endNode.getId());
        edge = flowEdgeRepository.save(edge);
        return flow;
    }

    @Transactional
    public Flow updateDraft(Long id, FlowDefinitionDTO dto) {
        Flow flow = getById(id);

        BeanUtils.copyProperties(dto, flow);
        flowRepository.save(flow);
        return flow;
    }

    public Flow getById(Long id) {
        return flowRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Flow not found"));
    }

    @Transactional
    public Flow publish(Long id) {
        Flow flow = getById(id);
        if (flow.getStatus() != FlowStatus.DRAFT) {
            throw new IllegalStateException("Only DRAFT flow can be published");
        }
        flow.setStatus(FlowStatus.PUBLISHED);
        return flowRepository.save(flow);
    }

    /* private void saveNodesAndEdges(Flow flow, FlowDefinitionDTO dto) {
         dto.getNodes().forEach(n -> {
             FlowNode node = new FlowNode();
             node.setFlowId(flow.getId());
             node.setNodeKey(n.getNodeKey());
             node.setNodeType(n.getNodeType());
             node.setExecutorType(n.getExecutorType());
             node.setConfig(n.getConfig());
             flowNodeRepository.save(node);
         });
         dto.getEdges().forEach(e -> {
             FlowEdge edge = new FlowEdge();
             edge.setFlowId(flow.getId());
             edge.setSourceNodeKey(e.getSource());
             edge.setTargetNodeKey(e.getTarget());
             edge.setConditionExpression(e.getConditionExpression());
             flowEdgeRepository.save(edge);
         });
     }
 */
    public List<Flow> findAll() {
        return flowRepository.findAll();
    }

    public void delete(Long id) {
        // 实现删除逻辑，比如：
        // 1. 检查是否存在
        // 2. 执行删除操作
        flowRepository.deleteById(id);
    }


    @Transactional
    public void updateCanvas(FlowCanvasRequest request) {
        for (FlowCanvasRequest.NodeRq node : request.getNodes()) {
            FlowNode flowNode = flowNodeRepository.findById(node.getId()).orElse(null);
            if (flowNode != null) {
                flowNode.setPositionX(node.getX());
                flowNode.setPositionY(node.getY());
                flowNodeRepository.save(flowNode);
            }
        }
        flowEdgeRepository.deleteByFlowId(request.getFlowId());
        for (FlowCanvasRequest.EdgeRq edge : request.getEdges()) {
            FlowEdge flowEdge = new FlowEdge();
            flowEdge.setFlowId(request.getFlowId());
            FlowNode sourceNode = flowNodeRepository.findById(edge.getFrom()).orElse(null);
            FlowNode targetNode = flowNodeRepository.findById(edge.getTo()).orElse(null);
            if (sourceNode != null && targetNode != null) {
                flowEdge.setSourceNodeKey(sourceNode.getNodeKey());
                flowEdge.setTargetNodeKey(targetNode.getNodeKey());
                flowEdge.setFromNodeId(sourceNode.getId());
                flowEdge.setToNodeId(targetNode.getId());
                flowEdgeRepository.save(flowEdge);
            }

        }

    }

    public FlowCanvasResult loadCanvas(Long flowId) {
        FlowCanvasResult result = new FlowCanvasResult();
        result.setNodes(flowNodeRepository.findByFlowId(flowId));
        result.setEdges(flowEdgeRepository.findByFlowId(flowId));
        return result;
    }
}
