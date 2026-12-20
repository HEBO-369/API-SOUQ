package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.HttpMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiEndPointRepository extends JpaRepository<ApiEndpointEntity,Integer> {
//    Optional<ApiEndpointEntity> findByApiProjectEntity(ApiEndpointEntity apiEndpointEntity);
//    Optional<ApiEndpointEntity> findByApiProjectEntityId(Integer projectId);
//List<ApiEndpointEntity> findAllByApiProjectEntity(ApiProjectEntity apiProjectEntity);
    List<ApiEndpointEntity> findAllByApiProject_Id(Integer projectId);
    List<ApiEndpointEntity> findAllByApiProject_IdAndIsActiveTrueOrderById(Integer projectId);
    Optional<ApiEndpointEntity> findByIdAndApiProject_Id(Integer endpointId, Integer projectId);
    List<ApiEndpointEntity> findAllByNormalizedPathAndHttpMethodAndApiProject_Id(String normalizedPath,HttpMethod method,Integer projectId);
    List<ApiEndpointEntity>
    findAllByApiProject_IdAndHttpMethod(
            Integer projectId,
            HttpMethod httpMethod
    );
}
