package com.alc.workflow.engine;

import com.alc.model.flow.*;
import com.alc.workflow.JsonExtractor;
import com.alc.workflow.engine.exec.NodeExecutor;
import com.alc.workflow.engine.exec.NodeExecutorRegistry;
import com.alc.workflow.engine.strategy.*;
import com.alc.workflow.engine.util.HttpNodeConfigAnalyzer;
import com.alc.workflow.repository.*;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
        return run(flowId, businessKey, contextJson, new StartExecutionStrategy());
    }

    @Override
    @Transactional
    public FlowInstance preCheck(Long flowId, String businessKey, String contextJson) {
        return run(flowId, businessKey, contextJson, new PreCheckExecutionStrategy());
    }

    @Override
    @Transactional
    public FlowInstance run(FlowInstance flowInstance) {

        if (flowInstance == null) {
            throw new IllegalArgumentException("FlowInstance cannot be null");
        }
        if (flowInstance.getFlowId() == null) {
            throw new IllegalArgumentException("FlowInstance.flowId cannot be null");
        }
        if (flowInstance.getBusinessKey() == null) {
            throw new IllegalArgumentException("FlowInstance.businessKey cannot be null");
        }
        if (flowInstance.getContext() == null) {
            throw new IllegalArgumentException("FlowInstance.context cannot be null");
        }
        return run(flowInstance.getFlowId(), flowInstance.getBusinessKey(), flowInstance.getContext(), new StartExecutionStrategy());

    }

    private FlowInstance run(
            Long flowId,
            String businessKey,
            String contextJson,
            NodeExecutionStrategy strategy
    ) {
        Flow flow = flowRepository.findById(flowId)
                .orElseThrow(() -> new IllegalArgumentException("Flow not found: " + flowId));
        if (flow.getStatus() != FlowStatus.PUBLISHED) {
            throw new IllegalStateException("Flow is not PUBLISHED, cannot run. flowId=" + flowId);
        }

        // 1) 创建实例
        FlowInstance instance = new FlowInstance();
        instance.setFlowId(flow.getId());
        instance.setFlowVersion(flow.getFlowVersion());
        instance.setBusinessKey(businessKey);
        instance.setStatus(FlowInstanceStatus.RUNNING);
        instance.setFlowOperationType(strategy.getOperationType());
        instance.setStartTime(new Date());
        instance.setContext(contextJson);
        instance.setInput(contextJson);
        flowInstanceRepository.save(instance);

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
                failInstance(instance, "Detected cycle at nodeKey=" + current.getNodeKey());
                return instance;
            }

            strategy.preCheck(current, instance);

            NodeExecutorRecord record = null;
            if (strategy.shouldCreateRecord()) {
                record = createRecord(instance, current);
            }
            String output = "";
            try {
                if (current.getNodeType() == NodeType.TASK && strategy.shouldExecuteTask()) {
                    NodeExecutor executor = nodeExecutorRegistry.getRequired(current.getExecutorType());
                    output = executor.execute(current, instance, record);
                    if (strategy.shouldMergeContext()) {
                        mergeContext(instance, current, output);
                    }
                }

                if (record != null) {
                    record.setStatus(ExecutorStatus.SUCCESS);
                    record.setEndTime(new Date());
                    nodeExecutorRecordRepository.save(record);
                }

            } catch (Exception e) {
                if (record != null) {
                    record.setStatus(ExecutorStatus.FAILED);
                    record.setErrorMessage(e.getMessage());
                    record.setEndTime(new Date());
                    nodeExecutorRecordRepository.save(record);
                }
                log.error(e.getMessage(), e);
                failInstance(instance, e.getMessage());
                return instance;
            }

            if (current.getNodeType() == NodeType.END) {
                instance.setStatus(FlowInstanceStatus.SUCCESS);
                instance.setEndTime(new Date());
                instance.setOutput(output);
                flowInstanceRepository.save(instance);
                return instance;
            }

            FlowNode next = pickNext(current, edges, nodeByKey);
            if (next == null) {
                instance.setStatus(FlowInstanceStatus.SUCCESS);
                instance.setEndTime(new Date());
                flowInstanceRepository.save(instance);
                return instance;
            }
            current = next;
        }
    }

    public static FlowNode pickNext(FlowNode current, List<FlowEdge> edges, Map<String, FlowNode> nodeByKey) {
        return edges.stream()
                .filter(e -> Objects.equals(e.getSourceNodeKey(), current.getNodeKey()))
                .map(e -> nodeByKey.get(e.getTargetNodeKey()))
                .findFirst()
                .orElse(null);
    }

    private NodeExecutorRecord createRecord(FlowInstance instance, FlowNode node) {
        NodeExecutorRecord record = new NodeExecutorRecord();
        record.setFlowInstanceId(instance.getId());
        record.setNodeId(node.getId());
        record.setNodeKey(node.getNodeKey());
        record.setStatus(ExecutorStatus.RUNNING);
        record.setStartTime(new Date());
        record.setRetryCount(0);
        return nodeExecutorRecordRepository.save(record);
    }

    private void failInstance(FlowInstance instance, String message) {
        instance.setStatus(FlowInstanceStatus.FAILED);
        instance.setEndTime(new Date());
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
