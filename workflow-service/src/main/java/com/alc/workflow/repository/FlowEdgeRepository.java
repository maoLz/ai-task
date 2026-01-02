package com.alc.workflow.repository;

import com.alc.model.flow.FlowEdge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlowEdgeRepository extends JpaRepository<FlowEdge, Long> {

    void deleteByFlowId(Long flowId);

    List<FlowEdge> findByFlowId(Long flowId);
}
