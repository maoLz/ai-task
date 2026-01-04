package com.alc.workflow.service;

import com.alc.model.flow.ExecutorType;
import com.alc.model.flow.FlowEdge;
import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.NodeExecutorRecord;
import com.alc.model.flow.ExecutorStatus;
import com.alc.model.flow.NodeType;
import com.alc.workflow.dto.HumanInfoResponse;
import com.alc.workflow.engine.exec.NodeExecutor;
import com.alc.workflow.engine.exec.NodeExecutorRegistry;
import com.alc.workflow.engine.util.HttpNodeConfigAnalyzer;
import com.alc.workflow.repository.FlowEdgeRepository;
import com.alc.workflow.repository.FlowNodeRepository;
import com.alc.workflow.repository.NodeExecutorRecordRepository;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NodeExecutorRecordService {

    private final NodeExecutorRecordRepository nodeExecutorRecordRepository;
    private final FlowNodeRepository flowNodeRepository;
    private final NodeExecutorRegistry nodeExecutorRegistry;
    private final FlowInstanceService flowInstanceService;
    private final FlowEdgeRepository flowEdgeRepository;

    public NodeExecutorRecord getById(Long id) {
        return nodeExecutorRecordRepository.findById(id).orElseThrow(() ->
                new IllegalArgumentException("NodeExecutorRecord not found with id: " + id));
    }

    public List<NodeExecutorRecord> getAll() {
        return nodeExecutorRecordRepository.findAll();
    }

    public void reExecute(Long id) throws Exception {
      /*  NodeExecutorRecord record = getById(id);
        FlowNode current = flowNodeRepository.findById(record.getNodeId()).orElseThrow(() -> new IllegalArgumentException("FlowNode not found with id: " + record.getNodeId()));
        FlowInstance instance = flowInstanceService.getById(record.getFlowInstanceId());
        try {
            if (current.getNodeType() == NodeType.TASK) {
                NodeExecutor executor = nodeExecutorRegistry.getRequired(current.getExecutorType());
                String output = executor.execute(current, instance, record);

                record.setOutput(output);
            }
            record.setStatus(ExecutorStatus.SUCCESS);
            record.setEndTime(new Date());
            nodeExecutorRecordRepository.save(record);
        } catch (Exception e) {
            record.setStatus(ExecutorStatus.FAILED);
            record.setErrorMessage(e.getMessage());
            record.setEndTime(new Date());
            nodeExecutorRecordRepository.save(record);
            log.error(e.getMessage(), e);
        }*/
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

    /*    nodeExecutorRecord.setFlowInstanceId(nodeExecutorRecordDetails.getFlowInstanceId());
        nodeExecutorRecord.setNodeId(nodeExecutorRecordDetails.getNodeId());
        nodeExecutorRecord.setNodeKey(nodeExecutorRecordDetails.getNodeKey());
        nodeExecutorRecord.setStatus(nodeExecutorRecordDetails.getStatus());
        nodeExecutorRecord.setInput(nodeExecutorRecordDetails.getInput());
        nodeExecutorRecord.setOutput(nodeExecutorRecordDetails.getOutput());
        nodeExecutorRecord.setErrorMessage(nodeExecutorRecordDetails.getErrorMessage());
        nodeExecutorRecord.setStartTime(nodeExecutorRecordDetails.getStartTime());
        nodeExecutorRecord.setEndTime(nodeExecutorRecordDetails.getEndTime());
        nodeExecutorRecord.setRetryCount(nodeExecutorRecordDetails.getRetryCount());*/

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

    public HumanInfoResponse getHumanInfo(Long id) {
        NodeExecutorRecord record = getById(id);
        FlowNode current = flowNodeRepository.findById(record.getNodeId()).orElseThrow(() -> new IllegalArgumentException("FlowNode not found with id: " + record.getNodeId()));
        JSONObject jsonObject = JSONObject.parseObject(current.getConfig());
        JSONArray formSchema = jsonObject.getJSONArray("formSchema");
        List<String> formSchemaNames = formSchema.stream().map(item -> ((JSONObject) item).getString("name")).toList();
        List<FlowEdge> edges = flowEdgeRepository.findByFlowId(current.getFlowId());
        List<String> options = edges.stream()
                .filter(edge -> edge.getSourceNodeKey().equals(current.getNodeKey()))
                .map(FlowEdge::getTargetNodeKey)
                .toList();
        List<FlowNode> flowNodes = flowNodeRepository.findByFlowId(current.getFlowId());
        List< HumanInfoResponse.NextNode> list = flowNodes.stream()
                .filter(option -> options.contains(option.getNodeKey()))
                .map(option -> {
                    HumanInfoResponse.NextNode nextNode = new HumanInfoResponse.NextNode();
                    nextNode.setNodeKey(option.getNodeKey());
                    nextNode.setLabel(option.getNodeName());
                    return nextNode;
                })
                .toList();
        HumanInfoResponse response = new HumanInfoResponse();
        response.setFlowInstanceId(record.getFlowInstanceId());
        response.setNodeId(record.getNodeId());
        response.setFormSchema(formSchemaNames);
        response.setOptions(list);
        return response;
    }
}
