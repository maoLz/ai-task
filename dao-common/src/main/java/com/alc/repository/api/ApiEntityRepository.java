package com.alc.repository.api;

import com.alc.model.api.ApiEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiEntityRepository extends JpaRepository<ApiEntity, Long> {
}
