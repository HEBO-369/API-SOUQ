package com.apisouq.backend.features.seller.repository;

import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ApiProjectRepository extends JpaRepository<ApiProjectEntity, Integer>,
        JpaSpecificationExecutor<ApiProjectEntity> {
}