package com.apisouq.backend.features.checkout.repository;

import com.apisouq.backend.features.checkout.entity.ApiKeyEntity;
import com.apisouq.backend.features.checkout.entity.ApiKeyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ApiKeyRepository extends JpaRepository<ApiKeyEntity, Integer> {

    Optional<ApiKeyEntity> findBySubscriptionIdAndStatus(Integer subscriptionId, ApiKeyStatus status);

    Optional<ApiKeyEntity> findByKeyHash(String keyHash);

    boolean existsBySubscriptionIdAndStatus(Integer subscriptionId, ApiKeyStatus status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE ApiKeyEntity k
        SET k.status = com.apisouq.backend.features.checkout.entity.ApiKeyStatus.REVOKED
        WHERE k.subscription.id = :subscriptionId
          AND k.status = com.apisouq.backend.features.checkout.entity.ApiKeyStatus.ACTIVE
        """)
    int revokeActiveKeysForSubscription(@Param("subscriptionId") Integer subscriptionId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE ApiKeyEntity k
        SET k.status = com.apisouq.backend.features.checkout.entity.ApiKeyStatus.EXPIRED
        WHERE k.status = com.apisouq.backend.features.checkout.entity.ApiKeyStatus.ACTIVE
          AND k.subscription.status = com.apisouq.backend.features.buyer.entity.SubscriptionStatus.EXPIRED
        """)
    int expireKeysForExpiredSubscriptions();
}