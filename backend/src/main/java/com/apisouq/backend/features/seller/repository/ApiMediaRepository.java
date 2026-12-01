package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiMediaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiMediaRepository extends JpaRepository<ApiMediaEntity, Integer> {
    List<ApiMediaEntity> findByApiProjectIdOrderByIdAsc(Integer apiId);
}