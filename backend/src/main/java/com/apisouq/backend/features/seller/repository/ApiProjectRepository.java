package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiProjectRepository extends JpaRepository<ApiProjectEntity, Integer>,
        JpaSpecificationExecutor<ApiProjectEntity> {

    Optional<ApiProjectEntity> findBySlug(String slug);
    List<ApiProjectEntity>findAllBySeller(SellerEntity seller);
    List<ApiProjectEntity> findAllBySeller_UserId(Integer userId);
}