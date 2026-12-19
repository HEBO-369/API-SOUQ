package com.apisouq.backend.features.checkout.repository;

import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Integer> {
    boolean existsByBuyerIdAndApiProjectIdAndStatus(Integer buyerId, Integer apiId, SubscriptionStatus status);
    Optional<SubscriptionEntity> findByStripeCheckoutSessionId(String stripeCheckoutSessionId);
    long countByBuyerIdAndApiProjectIdAndStatus(Integer buyerId, Integer apiId, SubscriptionStatus status);
    List<SubscriptionEntity> findAllByBuyerIdAndPlanIdAndStatus(Integer buyerId, Integer planId, SubscriptionStatus status);
    @EntityGraph(attributePaths = {"apiProject", "plan"})
    Optional<SubscriptionEntity> findWithDetailsById(Integer id);

    @EntityGraph(attributePaths = {"apiProject", "plan"})
    List<SubscriptionEntity> findAllWithDetailsByBuyerIdOrderByCreatedAtDesc(Integer buyerId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE SubscriptionEntity s
        SET s.status = com.apisouq.backend.features.buyer.entity.SubscriptionStatus.CANCELLED, s.updatedAt = :now
        WHERE s.status = com.apisouq.backend.features.buyer.entity.SubscriptionStatus.PENDING AND s.createdAt < :cutoff
        """)
    int cancelStalePendingSubscriptions(
            @Param("cutoff") LocalDateTime cutoff,
            @Param("now") LocalDateTime now
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE SubscriptionEntity s
        SET s.status = com.apisouq.backend.features.buyer.entity.SubscriptionStatus.EXPIRED, s.updatedAt = :now
        WHERE s.status = com.apisouq.backend.features.buyer.entity.SubscriptionStatus.ACTIVE AND s.endDate < :now
        """)
    int expireEndedActiveSubscriptions(@Param("now") LocalDateTime now);
    //to check this user have this subscription
    @EntityGraph(attributePaths = {"apiProject", "plan"})
    Optional<SubscriptionEntity> findWithDetailsByIdAndBuyerId(
            Integer id,
            Integer buyerId
    );
}