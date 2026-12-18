package com.apisouq.backend.features.seller.dto;

import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;
import java.math.BigDecimal;

public record SubscriptionPlanResponse(
        Integer id, Integer apiId, String name, BigDecimal price, Integer durationDays,
        Integer requestLimit, Integer rateLimitPerMinute, boolean isActive
) {
    public static SubscriptionPlanResponse from(SubscriptionPlanEntity plan) {
        return new SubscriptionPlanResponse(plan.getId(), plan.getApiProject().getId(), plan.getName(),
                plan.getPrice(), plan.getDurationDays(), plan.getRequestLimit(), plan.getRateLimitPerMinute(),
                Boolean.TRUE.equals(plan.getIsActive()));
    }
}
