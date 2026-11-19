package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.entity.ApiEndpointEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApiEndpointRepository extends JpaRepository<ApiEndpointEntity, Integer> {
    List<ApiEndpointEntity> findByApiProjectId(Integer apiId);
}