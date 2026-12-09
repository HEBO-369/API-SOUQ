package com.apisouq.backend.features.checkout.repository;

import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.entity.PaymentTransactionEntity;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SubscriptionPlanRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Sql("/sql/checkout-test-data.sql")
class CheckoutRepositoryTest {

    private static final int BUYER_WITH_ACTIVE_SUB = 9103;
    private static final int BUYER_WITH_PENDING_SUB = 9104;
    private static final int OCR_API_ID = 9101;
    private static final int PRO_PLAN_ID = 9101;

    @Autowired
    private SubscriptionRepository subscriptionRepository;
    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;
    @Autowired
    private ProcessedWebhookEventRepository processedWebhookEventRepository;
    @Autowired
    private ApiProjectRepository apiProjectRepository;
    @Autowired
    private SubscriptionPlanRepository subscriptionPlanRepository;

    @Nested
    @DisplayName("Subscription Queries & Partial Unique Indexes")
    class SubscriptionConstraints {

        @Test
        void shouldDetectExistingActiveSubscriptionOnly() {
            assertThat(subscriptionRepository.existsByBuyerIdAndApiProjectIdAndStatus(
                    BUYER_WITH_ACTIVE_SUB, OCR_API_ID, SubscriptionStatus.ACTIVE)).isTrue();

            assertThat(subscriptionRepository.existsByBuyerIdAndApiProjectIdAndStatus(
                    BUYER_WITH_PENDING_SUB, OCR_API_ID, SubscriptionStatus.ACTIVE)).isFalse();
        }

        @Test
        void shouldFindSubscriptionByStripeCheckoutSessionId() {
            Optional<SubscriptionEntity> found =
                    subscriptionRepository.findByStripeCheckoutSessionId("cs_test_pending_9102");

            assertThat(found).isPresent();
            assertThat(found.get().getBuyerId()).isEqualTo(BUYER_WITH_PENDING_SUB);
            assertThat(found.get().getStatus()).isEqualTo(SubscriptionStatus.PENDING);
        }

        @Test
        void shouldRejectSecondActiveSubscriptionForSameBuyerAndApi() {
            SubscriptionEntity duplicateActive = buildSubscription(
                    BUYER_WITH_ACTIVE_SUB, SubscriptionStatus.ACTIVE, "cs_test_dup_active");

            assertThatThrownBy(() -> subscriptionRepository.saveAndFlush(duplicateActive))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        @Test
        void shouldAllowMultiplePendingSubscriptionsForSameBuyerAndApi() {
            SubscriptionEntity secondPending = buildSubscription(
                    BUYER_WITH_PENDING_SUB, SubscriptionStatus.PENDING, "cs_test_second_pending");

            SubscriptionEntity saved = subscriptionRepository.saveAndFlush(secondPending);

            assertThat(saved.getId()).isNotNull();
        }

        @Test
        void shouldRejectDuplicateStripeCheckoutSessionId() {
            SubscriptionEntity duplicateSession = buildSubscription(
                    BUYER_WITH_PENDING_SUB, SubscriptionStatus.PENDING, "cs_test_pending_9102");

            assertThatThrownBy(() -> subscriptionRepository.saveAndFlush(duplicateSession))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }

        private SubscriptionEntity buildSubscription(int buyerId, SubscriptionStatus status, String sessionId) {
            ApiProjectEntity api = apiProjectRepository.getReferenceById(OCR_API_ID);
            SubscriptionPlanEntity plan = subscriptionPlanRepository.getReferenceById(PRO_PLAN_ID);
            return SubscriptionEntity.builder()
                    .buyerId(buyerId)
                    .apiProject(api)
                    .plan(plan)
                    .status(status)
                    .stripeCheckoutSessionId(sessionId)
                    .build();
        }
    }

    @Nested
    @DisplayName("Webhook & Payment Idempotency")
    class IdempotencyConstraints {

        @Test
        void shouldInsertWebhookEventOnceAndIgnoreDuplicate() {
            int firstInsert = processedWebhookEventRepository.insertIfAbsent(
                    "evt_test_123", "checkout.session.completed");
            int duplicateInsert = processedWebhookEventRepository.insertIfAbsent(
                    "evt_test_123", "checkout.session.completed");

            assertThat(firstInsert).isEqualTo(1);
            assertThat(duplicateInsert).isEqualTo(0);
        }

        @Test
        void shouldRejectDuplicatePaymentIntentReference() {
            SubscriptionEntity sub = subscriptionRepository.getReferenceById(9102);

            paymentTransactionRepository.saveAndFlush(PaymentTransactionEntity.builder()
                    .buyerId(BUYER_WITH_PENDING_SUB)
                    .subscription(sub)
                    .amount(new BigDecimal("100.00"))
                    .platformFee(new BigDecimal("10.00"))
                    .sellerAmount(new BigDecimal("90.00"))
                    .externalReference("pi_test_unique_1")
                    .status("COMPLETED")
                    .build());

            PaymentTransactionEntity duplicatePayment = PaymentTransactionEntity.builder()
                    .buyerId(BUYER_WITH_PENDING_SUB)
                    .subscription(sub)
                    .amount(new BigDecimal("100.00"))
                    .platformFee(new BigDecimal("10.00"))
                    .sellerAmount(new BigDecimal("90.00"))
                    .externalReference("pi_test_unique_1")
                    .status("COMPLETED")
                    .build();

            assertThatThrownBy(() -> paymentTransactionRepository.saveAndFlush(duplicatePayment))
                    .isInstanceOf(DataIntegrityViolationException.class);
        }
    }

    @Nested
    @DisplayName("Subscription Cleanup Queries")
    class CleanupQueries {

        @Autowired
        private EntityManager entityManager;

        @Test
        void shouldCancelOnlyStalePendingSubscriptions() {
            LocalDateTime now = LocalDateTime.of(2026, 12, 9, 12, 0);
            LocalDateTime cutoff = now.minusHours(24);

            // 9102 is PENDING in checkout-test-data.sql -> make it 25h old (stripe session expired )
            entityManager.createNativeQuery("UPDATE subscriptions SET created_at = :ts WHERE id = :id")
                    .setParameter("ts", now.minusHours(25))
                    .setParameter("id", 9102)
                    .executeUpdate();

            // Create a fresh PENDING subscription (only 1h old) that must NOT be cancelled
            SubscriptionEntity freshPending = subscriptionRepository.saveAndFlush(
                    SubscriptionEntity.builder()
                            .buyerId(9104)
                            .apiProject(entityManager.getReference(ApiProjectEntity.class, 9102))
                            .plan(entityManager.getReference(SubscriptionPlanEntity.class, 9103))
                            .status(SubscriptionStatus.PENDING)
                            .stripeCheckoutSessionId("cs_test_fresh_pending")
                            .build()
            );
            entityManager.createNativeQuery("UPDATE subscriptions SET created_at = :ts WHERE id = :id")
                    .setParameter("ts", now.minusHours(1))
                    .setParameter("id", freshPending.getId())
                    .executeUpdate();

            int updated = subscriptionRepository.cancelStalePendingSubscriptions(cutoff, now);

            assertThat(updated).isGreaterThanOrEqualTo(1);
            assertThat(subscriptionRepository.findById(9102).orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
            assertThat(subscriptionRepository.findById(freshPending.getId()).orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.PENDING);
            assertThat(subscriptionRepository.findById(9101).orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        }

        @Test
        void shouldExpireOnlyActiveSubscriptionsPastEndDate() {
            LocalDateTime now = LocalDateTime.of(2026, 12, 9, 12, 0);

            // 9101 is ACTIVE in checkout-test-data.sql -> set end_date in the past ( subscription expired )
            entityManager.createNativeQuery("UPDATE subscriptions SET end_date = :end WHERE id = :id")
                    .setParameter("end", now.minusMinutes(1))
                    .setParameter("id", 9101)
                    .executeUpdate();

            // Create another ACTIVE subscription whose end_date is still in the future
            SubscriptionEntity validActive = subscriptionRepository.saveAndFlush(
                    SubscriptionEntity.builder()
                            .buyerId(9104)
                            .apiProject(entityManager.getReference(ApiProjectEntity.class, 9102))
                            .plan(entityManager.getReference(SubscriptionPlanEntity.class, 9103))
                            .status(SubscriptionStatus.ACTIVE)
                            .startDate(now.minusDays(5))
                            .endDate(now.plusDays(25))
                            .stripeCheckoutSessionId("cs_test_valid_active")
                            .build()
            );

            int updated = subscriptionRepository.expireEndedActiveSubscriptions(now);

            assertThat(updated).isGreaterThanOrEqualTo(1);
            assertThat(subscriptionRepository.findById(9101).orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.EXPIRED);
            assertThat(subscriptionRepository.findById(validActive.getId()).orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
            assertThat(subscriptionRepository.findById(9102).orElseThrow().getStatus()).isEqualTo(SubscriptionStatus.PENDING);
        }
    }
}