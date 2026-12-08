package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;

@Repository
public interface ApiProjectRepository extends JpaRepository<ApiProjectEntity, Integer>,
        JpaSpecificationExecutor<ApiProjectEntity> {
    @Modifying
    @Query(value = "UPDATE api_projects SET total_revenue = COALESCE(total_revenue, 0) + :amount WHERE id = :apiId", nativeQuery = true)
    void addRevenue(@Param("apiId") Integer apiId, @Param("amount") BigDecimal amount);
}