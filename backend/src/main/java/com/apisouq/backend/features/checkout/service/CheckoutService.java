package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.common.exception.ResourceNotFoundException;
import com.apisouq.backend.features.checkout.dto.CheckoutPlanSummaryResponse;
import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionResponse;
import com.apisouq.backend.features.checkout.dto.SubscriptionStatusResponse;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import com.apisouq.backend.features.seller.repository.SubscriptionPlanRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CheckoutService {
    private final SubscriptionPlanRepository subscriptionPlanRepository;

    @Transactional(readOnly = true)
    public CheckoutPlanSummaryResponse getCheckoutPlanSummary(Integer planId) {
        SubscriptionPlanEntity plan = subscriptionPlanRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription plan not found."));

        ApiProjectEntity api = plan.getApiProject();

// Hide plans of unpublished/rejected APIs so buyers can't enumerate them by ID
        if (!"ACTIVE".equalsIgnoreCase(String.valueOf(api.getStatus()))) {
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
    public CreateCheckoutSessionResponse createCheckoutSession(Integer buyerId, Integer planId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SubscriptionStatusResponse getSubscriptionStatus(Integer buyerId, Integer subscriptionId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}