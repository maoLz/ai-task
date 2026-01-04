package com.alc.workflow.engine.strategy;


import com.alc.model.flow.FlowOperationType;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author lizhong.zhang@yituishui.com
 * @since 2026/1/3
 */
@Component
@AllArgsConstructor
public class NodeExecutionStrategyFactory {

    private final List<NodeExecutionStrategy> strategies;

    public NodeExecutionStrategy getStrategy(FlowOperationType operationType) {
        return strategies.stream()
                .filter(s -> s.getOperationType() == operationType)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No strategy found for operationType=" + operationType));
    }


}
