package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApiEndPointRepository extends JpaRepository<ApiEndpointEntity,Integer> {
}
