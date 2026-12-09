package com.apisouq.backend.features.checkout.repository;

import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Integer> {
    boolean existsByBuyerIdAndApiProjectIdAndStatus(Integer buyerId, Integer apiId, String status);
    Optional<SubscriptionEntity> findByStripeCheckoutSessionId(String stripeCheckoutSessionId);
    long countByBuyerIdAndApiProjectIdAndStatus(Integer buyerId, Integer apiId, String status);
    List<SubscriptionEntity> findAllByBuyerIdAndPlanIdAndStatus(Integer buyerId, Integer planId, String status);
    @EntityGraph(attributePaths = {"apiProject", "plan"})
    Optional<SubscriptionEntity> findWithDetailsById(Integer id);
}