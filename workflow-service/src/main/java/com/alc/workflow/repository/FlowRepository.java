package com.alc.workflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.alc.model.flow.Flow;

public interface FlowRepository extends JpaRepository<Flow, Long> {
}
