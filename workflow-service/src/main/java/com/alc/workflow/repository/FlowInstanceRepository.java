package com.alc.workflow.repository;

import com.alc.model.flow.FlowInstance;
import com.alc.model.flow.FlowInstanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FlowInstanceRepository extends JpaRepository<FlowInstance, Long> {

    List<FlowInstance> findByFlowId(Long flowId);

    List<FlowInstance> findByStatus(FlowInstanceStatus status);

    List<FlowInstance> findByBusinessKey(String businessKey);

    void deleteByFlowId(Long flowId);
}
