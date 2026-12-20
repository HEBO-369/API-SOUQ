package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import com.apisouq.backend.features.apikey.entity.ApiKeyStatus;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.checkout.dto.ApiKeyRetrievalResponse;
import com.apisouq.backend.features.checkout.dto.CheckoutPlanSummaryResponse;
import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionResponse;
import com.apisouq.backend.features.checkout.dto.SubscriptionStatusResponse;
import com.apisouq.backend.features.checkout.entity.SubscriptionEntity;
import com.apisouq.backend.features.checkout.gateway.StripeGateway;
import com.apisouq.backend.features.apikey.repository.ApiKeyRepository;
import com.apisouq.backend.features.checkout.repository.SubscriptionRepository;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.SubscriptionPlanRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckoutService {
    private final SubscriptionPlanRepository subscriptionPlanRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final CheckoutEligibilityValidator eligibilityValidator;
    private final FeeCalculator feeCalculator;
    private final StripeGateway stripeGateway;
    private final ApiKeyService apiKeyService;
    private final ApiKeyRepository apiKeyRepository;
    private final Clock clock;

    @Transactional(readOnly = true)
    public CheckoutPlanSummaryResponse getCheckoutPlanSummary(Integer planId) {
        SubscriptionPlanEntity plan = subscriptionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found."));

        ApiProjectEntity api = plan.getApiProject();

// Hide plans of unpublished/rejected APIs so buyers can't enumerate them by ID
        if (!api.isPublished()) {
            throw new ResourceNotFoundException("Subscription plan not found.");
        }

        return new CheckoutPlanSummaryResponse(
                plan.getId(),
                api.getId(),
                api.getTitle(),
                plan.getName(),
                plan.getPrice(),
                plan.getDurationDays(),
                plan.getRequestLimit(),
                plan.getRateLimitPerMinute(),
                Boolean.TRUE.equals(plan.getIsActive())
        );
    }
    @Transactional
    public CreateCheckoutSessionResponse createCheckoutSession(Integer buyerId, Integer planId) {
        SubscriptionPlanEntity plan = subscriptionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found."));

        ApiProjectEntity api = plan.getApiProject();
        SellerEntity seller = api.getSeller();

        boolean hasActiveSubscription = subscriptionRepository
                .existsByBuyerIdAndApiProjectIdAndStatus(buyerId, api.getId(), SubscriptionStatus.ACTIVE);

        CheckoutEligibilityContext eligibilityContext = new CheckoutEligibilityContext(
                buyerId,
                seller.getUserId(),
                Boolean.TRUE.equals(plan.getIsActive()),
                api.isPublished(),
                seller.getStripeAccountId(),
                Boolean.TRUE.equals(seller.getTransfersEnabled()),
                hasActiveSubscription
        );
        eligibilityValidator.validate(eligibilityContext);

        FeeBreakdown fees = feeCalculator.calculate(plan.getPrice());

        List<SubscriptionEntity> existingPending = subscriptionRepository
                .findAllByBuyerIdAndPlanIdAndStatus(buyerId, plan.getId(), SubscriptionStatus.PENDING);
        // Cancel all previous pending subscriptions
        for (SubscriptionEntity pending : existingPending) {
            pending.setStatus(SubscriptionStatus.CANCELLED);
        }
        subscriptionRepository.saveAll(existingPending);

        SubscriptionEntity subscription = SubscriptionEntity.builder()
                .buyerId(buyerId)
                .apiProject(api)
                .plan(plan)
                .status(SubscriptionStatus.PENDING)
                .requestsUsed(0)
                // Snapshot of the purchased terms: later plan edits must not change existing subscriptions.
                .purchasedPrice(plan.getPrice())
                .durationDays(plan.getDurationDays())
                .requestLimit(plan.getRequestLimit())
                .rateLimitPerMinute(plan.getRateLimitPerMinute())
                .build();
        subscription = subscriptionRepository.saveAndFlush(subscription);

        StripeGateway.StripeCheckoutSessionResult session = stripeGateway.createCheckoutSession(
                new StripeGateway.StripeCheckoutSessionCommand(
                        subscription.getId(),
                        plan.getName(),
                        fees.totalCents(),
                        fees.feeCents(),
                        seller.getStripeAccountId()
                )
        );

        subscription.setStripeCheckoutSessionId(session.sessionId());
        subscriptionRepository.save(subscription);

        return new CreateCheckoutSessionResponse(subscription.getId(), session.checkoutUrl());
    }

    @Transactional
    public SubscriptionStatusResponse getSubscriptionStatus(Integer buyerId, Integer subscriptionId) {
        SubscriptionEntity subscription = subscriptionRepository.findWithDetailsById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found."));

        if (!subscription.getBuyerId().equals(buyerId)) {
            throw new ResourceNotFoundException("Subscription not found.");
        }

        syncExpirationIfNeeded(subscription);

        boolean hasActiveKey = apiKeyRepository.existsBySubscriptionIdAndStatus(
                subscription.getId(), ApiKeyStatus.ACTIVE);
        boolean apiKeyAvailable = subscription.getStatus() == SubscriptionStatus.ACTIVE
                && hasActiveKey
                && apiKeyService.hasAvailableRawKey(subscription.getId());

        return toStatusResponse(subscription, hasActiveKey, apiKeyAvailable);
    }

    @Transactional
    public List<SubscriptionStatusResponse> getBuyerSubscriptions(Integer buyerId) {
        return subscriptionRepository.findAllWithDetailsByBuyerIdOrderByCreatedAtDesc(buyerId)
                .stream()
                .map(sub -> {
                    syncExpirationIfNeeded(sub);
                    boolean hasActiveKey = apiKeyRepository.existsBySubscriptionIdAndStatus(
                            sub.getId(), ApiKeyStatus.ACTIVE);
                    boolean apiKeyAvailable = sub.getStatus() == SubscriptionStatus.ACTIVE
                            && hasActiveKey
                            && apiKeyService.hasAvailableRawKey(sub.getId());
                    return toStatusResponse(sub, hasActiveKey, apiKeyAvailable);
                })
                .toList();
    }

    @Transactional
    public ApiKeyRetrievalResponse retrieveOneTimeApiKey(Integer buyerId, Integer subscriptionId) {
        SubscriptionEntity subscription = subscriptionRepository.findWithDetailsById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found."));

        if (!subscription.getBuyerId().equals(buyerId)) {
            throw new AccessDeniedException("You are not authorized to access this subscription's API key.");
        }

        syncExpirationIfNeeded(subscription);

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("Subscription is not active.");
        }

        if (!apiKeyRepository.existsBySubscriptionIdAndStatus(subscriptionId, ApiKeyStatus.ACTIVE)) {
            throw new ResourceNotFoundException("No active API key found for this subscription.");
        }

        String rawApiKey = apiKeyService.consumeOneTimePlaintextKey(subscriptionId);
        if (rawApiKey == null || rawApiKey.isBlank()) {
            throw new IllegalStateException("API key has already been retrieved or is no longer available.");
        }

        return new ApiKeyRetrievalResponse(subscriptionId, rawApiKey);
    }

    @Transactional
    public ApiKeyRetrievalResponse rotateSubscriptionApiKey(Integer buyerId, Integer subscriptionId) {
        SubscriptionEntity subscription = subscriptionRepository.findWithDetailsById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found."));

        if (!subscription.getBuyerId().equals(buyerId)) {
            throw new ResourceNotFoundException("Subscription not found.");
        }

        syncExpirationIfNeeded(subscription);

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("API keys can only be rotated for ACTIVE subscriptions.");
        }

        String newPlaintextKey = apiKeyService.rotateApiKey(subscription);
        return new ApiKeyRetrievalResponse(subscription.getId(), newPlaintextKey);
    }

    private void syncExpirationIfNeeded(SubscriptionEntity subscription) {
        LocalDateTime now = LocalDateTime.now(clock.withZone(ZoneOffset.UTC));
        if (subscription.getStatus() == SubscriptionStatus.ACTIVE
                && subscription.getEndDate() != null
                && subscription.getEndDate().isBefore(now)) {
            subscription.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepository.saveAndFlush(subscription);
            apiKeyRepository.findBySubscriptionIdAndStatus(subscription.getId(), ApiKeyStatus.ACTIVE)
                    .ifPresent(key -> {
                        key.setStatus(ApiKeyStatus.EXPIRED);
                        apiKeyRepository.saveAndFlush(key);
                    });
        }
    }

    private SubscriptionStatusResponse toStatusResponse(
            SubscriptionEntity subscription,
            boolean hasActiveKey,
            boolean apiKeyAvailable
    ) {
        return new SubscriptionStatusResponse(
                subscription.getId(),
                subscription.getApiProject().getId(),
                subscription.getPlan().getId(),
                subscription.getApiProject().getTitle(),
                subscription.getPlan().getName(),
                subscription.getStatus() != null ? subscription.getStatus().name() : null,
                subscription.getStartDate(),
                subscription.getEndDate(),
                subscription.getRequestsUsed(),
                subscription.getRequestLimit(),
                hasActiveKey,
                apiKeyAvailable
        );
    }
}
