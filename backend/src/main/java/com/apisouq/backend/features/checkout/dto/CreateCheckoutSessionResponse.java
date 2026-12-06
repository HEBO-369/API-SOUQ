package com.apisouq.backend.features.checkout.dto;

public record CreateCheckoutSessionResponse(
        Integer subscriptionId,
        String checkoutUrl
) {}
