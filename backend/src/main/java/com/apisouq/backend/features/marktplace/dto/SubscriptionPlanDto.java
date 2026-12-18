package com.apisouq.backend.features.marktplace.dto;

import java.math.BigDecimal;

public record SubscriptionPlanDto(
        Integer id,
        String name,
        BigDecimal price,
        Integer requestLimit,
        Integer rateLimitPerMinute,
        Integer durationDays
) {}
