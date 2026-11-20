package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiAnalyticsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ApiAnalyticsRepository extends JpaRepository<ApiAnalyticsEntity, Integer> {
}