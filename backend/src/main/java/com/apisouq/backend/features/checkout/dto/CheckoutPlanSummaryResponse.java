package com.apisouq.backend.features.checkout.dto;

import java.math.BigDecimal;

public record CheckoutPlanSummaryResponse(
        Integer planId,
        Integer apiId,
        String apiName,
        String planName,
        BigDecimal price,
        Integer durationDays,
        Integer requestLimit,
        Integer rateLimitPerMinute,
        boolean active
) {}