package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApiEndPointRepository extends JpaRepository<ApiEndpointEntity,Integer> {
//    Optional<ApiEndpointEntity> findByApiProjectEntity(ApiEndpointEntity apiEndpointEntity);
//    Optional<ApiEndpointEntity> findByApiProjectEntityId(Integer projectId);
//
}
