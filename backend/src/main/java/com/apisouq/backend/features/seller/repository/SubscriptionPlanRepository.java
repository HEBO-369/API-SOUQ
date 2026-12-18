package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlanEntity, Integer> {
    List<SubscriptionPlanEntity> findAllByApiProject_IdOrderByPriceAsc(Integer projectId);
    Optional<SubscriptionPlanEntity> findByIdAndApiProject_Id(Integer planId, Integer projectId);
    boolean existsByApiProject_IdAndIsActiveTrue(Integer projectId);
    List<ApiEndpointEntity> findAllByApiProject_IdAndIsActiveTrue(Integer projectId);
}