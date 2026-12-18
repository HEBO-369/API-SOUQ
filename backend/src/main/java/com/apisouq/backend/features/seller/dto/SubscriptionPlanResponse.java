package com.apisouq.backend.features.seller.dto;

import com.apisouq.backend.features.seller.entity.SubscriptionPlanEntity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SubscriptionPlanResponse(
        Integer id,
        Integer projectId,
        String name,
        BigDecimal price,
        Integer durationDays,
        Integer requestLimit,
        Integer rateLimitPerMinute,
        Boolean isActive,
        LocalDateTime createdAt
) {
    public static SubscriptionPlanResponse from(SubscriptionPlanEntity entity) {
        return new SubscriptionPlanResponse(
                entity.getId(),
                entity.getApiProject().getId(),
                entity.getName(),
                entity.getPrice(),
                entity.getDurationDays(),
                entity.getRequestLimit(),
                entity.getRateLimitPerMinute(),
                entity.getIsActive(),
                entity.getCreatedAt()
        );
    }
}