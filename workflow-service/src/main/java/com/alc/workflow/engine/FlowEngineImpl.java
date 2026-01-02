package com.alc.workflow.engine;

import com.alc.model.flow.*;
import com.alc.workflow.JsonExtractor;
import com.alc.workflow.engine.exec.NodeExecutor;
import com.alc.workflow.engine.exec.NodeExecutorRegistry;

import com.alc.workflow.repository.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FlowEngineImpl implements FlowEngine {

    private final FlowRepository flowRepository;
    private final FlowNodeRepository flowNodeRepository;
    private final FlowEdgeRepository flowEdgeRepository;

    private final FlowInstanceRepository flowInstanceRepository;
    private final NodeExecutorRecordRepository nodeExecutorRecordRepository;

    private final NodeExecutorRegistry nodeExecutorRegistry;



    @Override
    @Transactional
    public FlowInstance start(Long flowId, String businessKey, String contextJson) {
        Flow flow = flowRepository.findById(flowId)
                .orElseThrow(() -> new IllegalArgumentException("Flow not found: " + flowId));
        if (flow.getStatus() != FlowStatus.PUBLISHED) {
            throw new IllegalStateException("Flow is not PUBLISHED, cannot start. flowId=" + flowId);
        }

        // 1) 创建实例
        FlowInstance instance = new FlowInstance();
        instance.setFlowId(flow.getId());
        instance.setFlowVersion(flow.getFlowVersion());
        instance.setBusinessKey(businessKey);
        instance.setStatus(FlowInstanceStatus.RUNNING);
        instance.setStartTime(new Date());
        instance.setContext(contextJson);
        instance.setInput(contextJson);
        flowInstanceRepository.save(instance);

        // 2) 读取定义
        List<FlowNode> nodes = flowNodeRepository.findByFlowId(flow.getId());
        List<FlowEdge> edges = flowEdgeRepository.findByFlowId(flow.getId());

        if (nodes == null || nodes.isEmpty()) {
            failInstance(instance, "Flow has no nodes");
            return instance;
        }

        Map<String, FlowNode> nodeByKey = nodes.stream()
                .collect(Collectors.toMap(FlowNode::getNodeKey, n -> n, (a, b) -> a));

        // 3) 找到START
        List<FlowNode> starts = nodes.stream().filter(n -> n.getNodeType() == NodeType.START).toList();
        if (starts.size() != 1) {
            failInstance(instance, "Flow must have exactly one START node");
            return instance;
        }
        FlowNode current = starts.get(0);

        // 4) 最简同步执行：从START开始，沿着edge一路走（只支持每个节点最多一个“默认出口”）
        Set<String> visited = new HashSet<>();
        while (true) {
            if (current == null) {
                failInstance(instance, "Reached null node during execution");
                return instance;
            }
            if (!visited.add(current.getNodeKey())) {
                failInstance(instance, "Detected cycle at nodeKey=" + current.getNodeKey());
                return instance;
            }

            // 执行当前节点（START/END 也会记录，但不实际执行executor）
            NodeExecutorRecord record = createRecord(instance, current);
            try {
                if (current.getNodeType() == NodeType.TASK) {
                    NodeExecutor executor = nodeExecutorRegistry.getRequired(current.getExecutorType());
                    String output = executor.execute(current, instance, record);
                    record.setOutput(output);
                    mergeContext(instance, current, output);
                }

                record.setStatus(ExecutorStatus.SUCCESS);
                record.setEndTime(new Date());
                nodeExecutorRecordRepository.save(record);

            } catch (Exception ex) {
                record.setStatus(ExecutorStatus.FAILED);
                record.setErrorMessage(ex.getMessage());
                record.setEndTime(new Date());
                nodeExecutorRecordRepository.save(record);
                log.error(ex.getMessage(), ex);
                failInstance(instance, "Node failed: nodeKey=" + current.getNodeKey() + ", err=" + ex.getMessage());
                return instance;
            }

            if (current.getNodeType() == NodeType.END) {
                instance.setStatus(FlowInstanceStatus.SUCCESS);
                instance.setEndTime(new Date());
                flowInstanceRepository.save(instance);
                return instance;
            }

            // 选择下一跳：优先选择 conditionExpression 为空的边（默认边）；否则取第一条
            FlowNode next = pickNext(current, edges, nodeByKey);
            if (next == null) {
                // 没有下一跳，认为成功结束（也可以认为失败，这里按“无END也结束”处理）
                instance.setStatus(FlowInstanceStatus.SUCCESS);
                instance.setEndTime(new Date());
                flowInstanceRepository.save(instance);
                return instance;
            }
            current = next;
        }
    }

    private FlowNode pickNext(FlowNode current, List<FlowEdge> edges, Map<String, FlowNode> nodeByKey) {
        List<FlowEdge> outs = edges.stream()
                .filter(e -> Objects.equals(e.getSourceNodeKey(), current.getNodeKey()))
                .toList();
        if (outs.isEmpty()) return null;

        FlowEdge chosen = outs.stream()
                .filter(e -> e.getConditionExpression() == null || e.getConditionExpression().isBlank())
                .findFirst()
                .orElse(outs.get(0));

        return nodeByKey.get(chosen.getTargetNodeKey());
    }

    private NodeExecutorRecord createRecord(FlowInstance instance, FlowNode node) {
        NodeExecutorRecord record = new NodeExecutorRecord();
        record.setFlowInstanceId(instance.getId());
        record.setNodeId(node.getId());
        record.setNodeKey(node.getNodeKey());
        record.setStatus(ExecutorStatus.RUNNING);
        record.setStartTime(new Date());
        record.setRetryCount(0);
        // input 最简：存 instance.context
        record.setInput(instance.getContext());
        return nodeExecutorRecordRepository.save(record);
    }

    private void failInstance(FlowInstance instance, String message) {
        instance.setStatus(FlowInstanceStatus.FAILED);
        instance.setEndTime(new Date());
        // 也可以把message写入context或单独字段（这里不改表结构）
        log.error(message);
        flowInstanceRepository.save(instance);
    }

    private void mergeContext(
            FlowInstance instance,
            FlowNode node,
            String outputJson
    ) {
        try {
            ObjectMapper mapper = new ObjectMapper();

            // 1. 原 context
            JsonNode root = instance.getContext() == null
                    ? mapper.createObjectNode()
                    : mapper.readTree(instance.getContext());

            ObjectNode context = (ObjectNode) root;

            // 2. nodes.nodeKey = output
            ObjectNode nodes = context.has("nodes")
                    ? (ObjectNode) context.get("nodes")
                    : context.putObject("nodes");

            JsonNode outputNode = mapper.readTree(outputJson);
            nodes.set(node.getNodeKey(), outputNode);

            // 3. outputMapping（可选）
            if (node.getConfig() != null) {
                JsonNode cfg = mapper.readTree(node.getConfig());
                if (cfg.has("outputMapping")) {
                    JsonNode mapping = cfg.get("outputMapping");
                    mapping.fields().forEachRemaining(e -> {
                        JsonNode v = JsonExtractor.extract(outputNode, e.getValue().asText());
                        if (!v.isMissingNode()) {
                            context.set(e.getKey(), v);
                        }
                    });
                }
            }

            instance.setContext(mapper.writeValueAsString(context));

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to merge node output into context", e);
        }
    }

}
