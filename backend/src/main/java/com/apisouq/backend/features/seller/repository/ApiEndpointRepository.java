package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApiEndpointRepository extends JpaRepository<ApiEndpointEntity, Integer> {
    List<ApiEndpointEntity> findByApiProjectIdOrderByIdAsc(Integer apiId);
}