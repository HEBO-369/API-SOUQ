package com.apisouq.backend.features.checkout.dto;

import java.time.LocalDateTime;

public record SubscriptionStatusResponse(
        Integer id,
        Integer apiId,
        Integer planId,
        String apiTitle,
        String planName,
        String status,
        LocalDateTime startDate,
        LocalDateTime endDate,
        Integer requestsUsed,
        Integer requestLimit,
        boolean hasActiveApiKey,
        boolean apiKeyAvailable
) {}
