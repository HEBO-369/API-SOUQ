package com.apisouq.backend.features.checkout.dto;

public record ApiKeyRetrievalResponse(
        Integer subscriptionId,
        String apiKey
) {}
