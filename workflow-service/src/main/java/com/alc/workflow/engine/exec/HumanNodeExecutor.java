package com.alc.workflow.engine.exec;

import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.NodeExecutorRecord;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/**
 * HUMAN 执行器（占位）：
 * 真正的人审/人工节点通常需要：
 * 1) 生成待办任务表 task（你后续可以加表）
 * 2) FlowEngine 在此节点挂起（实例RUNNING，节点记录RUNNING）
 * 3) 人工完成后再推进
 *
 * 本最简版：直接返回一个提示输出。
 */
@Component
public class HumanNodeExecutor implements NodeExecutor {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public String execute(FlowNode node, FlowInstance instance, NodeExecutorRecord record) throws Exception {
        return mapper.createObjectNode()
                .put("note", "HUMAN node is a stub in minimal engine. Implement task/todo + resume later.")
                .put("nodeKey", node.getNodeKey())
                .toString();
    }
}
