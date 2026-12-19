package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.entity.PaymentTransactionEntity;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway.ParsedWebhookEvent;
import com.apisouq.backend.features.checkout.repository.PaymentTransactionRepository;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.repository.ApiProjectRepository;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Slf4j
@Service
@RequiredArgsConstructor
public class FulfillmentService {

    private final SubscriptionRepository subscriptionRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;
    private final ApiProjectRepository apiProjectRepository;
    private final SellerRepository sellerRepository;
    private final FeeCalculator feeCalculator;
    private final SubscriptionDateCalculator subscriptionDateCalculator;
    private final ApiKeyService apiKeyService;

    @Transactional
    public void fulfillCheckoutSession(ParsedWebhookEvent event) {
        if (event.checkoutSessionId() == null || event.checkoutSessionId().isBlank()) {
            log.warn("Missing checkoutSessionId in Stripe event {}", event.eventId());
            return;
        }

        SubscriptionEntity subscription = subscriptionRepository
                .findByStripeCheckoutSessionId(event.checkoutSessionId())
                .orElse(null);

        // ignore unknown sessions (e.g. Stripe CLI tests) so Stripe doesn't retry
        if (subscription == null) {
            log.warn("No subscription found for Stripe session {}; acknowledging event {}",
                    event.checkoutSessionId(), event.eventId());
            return;
        }

        if (subscription.getStatus() != SubscriptionStatus.PENDING) {
            log.warn("Subscription {} is already in status {}; skipping event {}",
                    subscription.getId(), subscription.getStatus(), event.eventId());
            return;
        }

        // skip if another checkout for the same API already went through
        ApiProjectEntity api = subscription.getApiProject();
        if (subscriptionRepository.existsByBuyerIdAndApiProjectIdAndStatus(
                subscription.getBuyerId(), api.getId(), SubscriptionStatus.ACTIVE)) {
            log.warn("Buyer {} already has an ACTIVE subscription on API {}; skipping subscription {}",
                    subscription.getBuyerId(), api.getId(), subscription.getId());
            return;
        }

        Instant startInstant = Instant.now();
        Instant endInstant = subscriptionDateCalculator.calculateEndDate(startInstant, subscription.getDurationDays());

        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setStartDate(LocalDateTime.ofInstant(startInstant, ZoneOffset.UTC));
        subscription.setEndDate(LocalDateTime.ofInstant(endInstant, ZoneOffset.UTC));
        subscriptionRepository.saveAndFlush(subscription);

        String rawApiKey = apiKeyService.issueInitialApiKey(subscription);

        FeeBreakdown fees = feeCalculator.calculate(subscription.getPurchasedPrice());
        PaymentTransactionEntity transaction = PaymentTransactionEntity.builder()
                .buyerId(subscription.getBuyerId())
                .subscription(subscription)
                .amount(subscription.getPurchasedPrice())
                .platformFee(fees.platformFee())
                .sellerAmount(fees.sellerAmount())
                .externalReference(event.paymentIntentId())
                .status("COMPLETED")
                .build();
        paymentTransactionRepository.saveAndFlush(transaction);

        apiProjectRepository.addRevenue(api.getId(), fees.sellerAmount());
        sellerRepository.addRevenue(api.getSeller().getUserId(), fees.sellerAmount());

        if (rawApiKey != null) {
            apiKeyService.storeRawKeyForOneTimeRetrieval(subscription.getId(), rawApiKey);
        }
    }

    public void expireCheckoutSession(ParsedWebhookEvent event) {
        if (event.checkoutSessionId() == null) {
            log.warn("Received checkout.session.expired without session ID; acknowledging event {}", event.eventId());
            return;
        }

        SubscriptionEntity subscription = subscriptionRepository
                .findByStripeCheckoutSessionId(event.checkoutSessionId())
                .orElse(null);

        if (subscription == null) {
            log.warn("No subscription found for expired Stripe session {}; acknowledging event {}",
                    event.checkoutSessionId(), event.eventId());
            return;
        }

        if (subscription.getStatus() != SubscriptionStatus.PENDING) {
            log.info("Subscription {} is in status {}; skipping expiration event {}",
                    subscription.getId(), subscription.getStatus(), event.eventId());
            return;
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscriptionRepository.saveAndFlush(subscription);
        log.info("Cancelled subscription {} after Stripe session {} expired",
                subscription.getId(), event.checkoutSessionId());
    }
}