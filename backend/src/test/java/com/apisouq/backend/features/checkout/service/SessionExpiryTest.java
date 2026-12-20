package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.ParsedWebhookEvent;
import com.apisouq.backend.features.checkout.repository.PaymentTransactionRepository;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionExpiryTest {

    @Mock private SubscriptionRepository subscriptionRepository;
    @Mock private PaymentTransactionRepository paymentTransactionRepository;
    @Mock private ApiProjectRepository apiProjectRepository;
    @Mock private SellerRepository sellerRepository;
    @Mock private FeeCalculator feeCalculator;
    @Mock private ApiKeyService apiKeyService;
    @Mock private SubscriptionDateCalculator dateCalculator;

    private FulfillmentService fulfillmentService;

    @BeforeEach
    void setUp() {
        fulfillmentService = new FulfillmentService(
                subscriptionRepository,
                paymentTransactionRepository,
                apiProjectRepository,
                sellerRepository,
                feeCalculator,
                dateCalculator, apiKeyService
        );
    }

    @Test
    void shouldCancelPendingSubscriptionWhenSessionExpires() {
        SubscriptionEntity sub = SubscriptionEntity.builder()
                .id(10)
                .status(SubscriptionStatus.PENDING)
                .stripeCheckoutSessionId("cs_expired_1")
                .build();
        when(subscriptionRepository.findByStripeCheckoutSessionId("cs_expired_1"))
                .thenReturn(Optional.of(sub));

        fulfillmentService.expireCheckoutSession(expiredEvent("evt_1", "cs_expired_1"));

        assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.CANCELLED);
        verify(subscriptionRepository).saveAndFlush(sub);
    }

    @Test
    void shouldNotTouchActiveSubscriptionWhenLateExpiredEventArrives() {
        SubscriptionEntity sub = SubscriptionEntity.builder()
                .id(11)
                .status(SubscriptionStatus.ACTIVE)
                .stripeCheckoutSessionId("cs_already_active")
                .build();
        when(subscriptionRepository.findByStripeCheckoutSessionId("cs_already_active"))
                .thenReturn(Optional.of(sub));

        fulfillmentService.expireCheckoutSession(expiredEvent("evt_2", "cs_already_active"));

        assertThat(sub.getStatus()).isEqualTo(SubscriptionStatus.ACTIVE);
        verify(subscriptionRepository, never()).saveAndFlush(any());
    }

    @Test
    void shouldIgnoreUnknownSessionWithoutThrowing() {
        when(subscriptionRepository.findByStripeCheckoutSessionId("cs_unknown"))
                .thenReturn(Optional.empty());

        fulfillmentService.expireCheckoutSession(expiredEvent("evt_3", "cs_unknown"));

        verify(subscriptionRepository, never()).saveAndFlush(any());
    }

    private ParsedWebhookEvent expiredEvent(String eventId, String sessionId) {
        return new ParsedWebhookEvent(eventId, "checkout.session.expired", sessionId, null, null, false);
    }
}