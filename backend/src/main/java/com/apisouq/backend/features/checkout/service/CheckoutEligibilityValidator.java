package com.apisouq.backend.features.checkout.service;

import java.util.Objects;

public class CheckoutEligibilityValidator {

    public void validate(CheckoutEligibilityContext context) {
        if (context == null) {
            throw new IllegalArgumentException("Checkout eligibility context must not be null.");
        }
        if (context.buyerId() == null || context.sellerId() == null) {
            throw new IllegalArgumentException("Buyer and seller IDs are required.");
        }
        if (!context.planActive()) {
            throw new IllegalArgumentException("This subscription plan is no longer active.");
        }
        if (!context.apiPublished()) {
            throw new IllegalArgumentException("This API is not available for purchase.");
        }
        if (Objects.equals(context.buyerId(), context.sellerId())) {
            throw new IllegalArgumentException("You cannot subscribe to your own API.");
        }
        if (context.sellerStripeAccountId() == null || context.sellerStripeAccountId().isBlank()) {
            throw new IllegalArgumentException("Seller payment account is not configured.");
        }
        if (!context.sellerTransfersEnabled()) {
            throw new IllegalArgumentException("Seller is not currently enabled to receive payments.");
        }
        if (context.hasActiveSubscription()) {
            throw new IllegalStateException("You already have an active subscription for this API.");
        }
    }
}