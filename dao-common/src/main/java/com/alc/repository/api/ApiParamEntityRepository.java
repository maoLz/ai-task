package com.alc.repository.api;

import com.alc.model.api.ApiParamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApiParamEntityRepository extends JpaRepository<ApiParamEntity, Long> {
}
