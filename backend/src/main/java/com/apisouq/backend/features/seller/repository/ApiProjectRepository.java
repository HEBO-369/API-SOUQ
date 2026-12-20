package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.HttpMethod;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.List;
import java.util.Optional;

import java.math.BigDecimal;


@Repository
public interface ApiProjectRepository extends JpaRepository<ApiProjectEntity, Integer>,
        JpaSpecificationExecutor<ApiProjectEntity> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ApiProjectEntity> findForUpdateById(Integer id);

    Optional<ApiProjectEntity> findBySlug(String slug);
    List<ApiProjectEntity>findAllBySeller(SellerEntity seller);
    List<ApiProjectEntity> findAllBySeller_UserId(Integer userId);

    @Modifying
    @Query(value = "UPDATE api_projects SET total_revenue = COALESCE(total_revenue, 0) + :amount WHERE id = :apiId", nativeQuery = true)
    void addRevenue(@Param("apiId") Integer apiId, @Param("amount") BigDecimal amount);


    Optional<ApiProjectEntity> findBySlugIgnoreCase(String slug);
}
