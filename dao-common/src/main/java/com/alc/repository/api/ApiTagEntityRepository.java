package com.alc.repository.api;

import com.alc.model.api.ApiTagEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiTagEntityRepository extends JpaRepository<ApiTagEntity, Long> {
}
