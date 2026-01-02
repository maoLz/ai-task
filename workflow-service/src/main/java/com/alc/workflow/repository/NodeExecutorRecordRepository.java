package com.alc.workflow.repository;

import com.alc.model.flow.NodeExecutorRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NodeExecutorRecordRepository extends JpaRepository<NodeExecutorRecord, Long> {

    List<NodeExecutorRecord> findByFlowInstanceIdOrderByIdAsc(Long flowInstanceId);

    void deleteByFlowInstanceId(Long id);
}
