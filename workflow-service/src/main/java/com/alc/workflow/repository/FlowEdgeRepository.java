package com.alc.workflow.repository;

import com.alc.model.flow.FlowEdge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FlowEdgeRepository extends JpaRepository<FlowEdge, Long> {

    void deleteByFlowId(Long flowId);

    List<FlowEdge> findByFlowId(Long flowId);

    Optional<FlowEdge> findByFlowIdAndToNodeId(Long flowId, Long id);
}
