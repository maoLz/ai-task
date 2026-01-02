package com.alc.workflow.engine.strategy;

import com.alc.model.flow.ExecutorType;
import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowNode;
import com.alc.model.flow.FlowOperationType;
import com.alc.model.flow.NodeType;
import com.alc.workflow.engine.util.HttpNodeConfigAnalyzer;
import com.alibaba.fastjson2.JSON;
import org.apache.commons.lang3.StringUtils;

public class PreCheckExecutionStrategy implements NodeExecutionStrategy {

    @Override
    public boolean shouldExecuteTask() {
        return false;
    }

    @Override
    public boolean shouldMergeContext() {
        return false;
    }

    @Override
    public boolean shouldCreateRecord() {
        return false;
    }

    @Override
    public FlowOperationType getOperationType() {
        return FlowOperationType.PRECHECK;
    }

    @Override
    public void preCheck(FlowNode node, FlowInstance instance) {
        if (node.getNodeType() == NodeType.TASK) {
            if (node.getExecutorType() == null) {
                throw new IllegalArgumentException(
                        "TASK node executorType missing, nodeKey=" + node.getNodeKey()
                );
            }
            if (node.getConfig() == null || node.getConfig().isBlank()) {
                throw new IllegalArgumentException(
                        "TASK node config missing, nodeKey=" + node.getNodeKey()
                );
            }
            if(node.getExecutorType() == ExecutorType.HTTP){
                String config = node.getConfig();
                String output = instance.getOutput();
                HttpNodeConfigAnalyzer.Result  result = null;
                if(StringUtils.isNotBlank(output)){
                    result = JSON.parseObject(output, HttpNodeConfigAnalyzer.Result.class);
                }else{
                    result = new HttpNodeConfigAnalyzer.Result();
                }
                HttpNodeConfigAnalyzer.analyze(node.getNodeKey(), config, result);
                instance.setOutput(JSON.toJSONString(result));
            }
        }
    }


}
