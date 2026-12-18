package com.apisouq.backend.features.apikey.repository;


import com.apisouq.backend.features.apikey.entity.ApiKeyEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ApiKeyRepository
        extends JpaRepository<ApiKeyEntity, Integer> {

    @EntityGraph(attributePaths = {
            "subscription",
            "subscription.apiProject",
            "subscription.plan",
            "subscription.plan.apiProject"
    })
    Optional<ApiKeyEntity> findByKeyHash(String keyHash);
}