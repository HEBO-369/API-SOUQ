package com.apisouq.backend.features.marktplace.repository;

import com.apisouq.backend.features.marktplace.entity.SubscriptionPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlanEntity, Integer> {
    List<SubscriptionPlanEntity> findByApiProjectIdAndIsActiveTrueOrderByPriceAsc(Integer apiId);
}