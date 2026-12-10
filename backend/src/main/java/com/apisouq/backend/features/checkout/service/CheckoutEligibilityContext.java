package com.apisouq.backend.features.checkout.service;

public record CheckoutEligibilityContext(
        Integer buyerId,
        Integer sellerId,
        boolean planActive,
        boolean apiPublished,
        String sellerStripeAccountId,
        boolean sellerTransfersEnabled,
        boolean hasActiveSubscription
) {}