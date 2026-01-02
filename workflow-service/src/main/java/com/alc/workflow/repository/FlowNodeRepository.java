package com.alc.workflow.repository;

import com.alc.model.flow.FlowNode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlowNodeRepository extends JpaRepository<FlowNode, Long> {

    void deleteByFlowId(Long flowId);

    List<FlowNode> findByFlowId(Long flowId);
}
