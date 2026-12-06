package com.apisouq.backend.features.checkout.service;

import com.apisouq.backend.features.checkout.dto.CreateCheckoutSessionResponse;
import com.apisouq.backend.features.checkout.dto.SubscriptionStatusResponse;
import org.springframework.stereotype.Service;

@Service
public class CheckoutService {

    public CreateCheckoutSessionResponse createCheckoutSession(Integer buyerId, Integer planId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SubscriptionStatusResponse getSubscriptionStatus(Integer buyerId, Integer subscriptionId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}