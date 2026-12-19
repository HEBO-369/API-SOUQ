package com.apisouq.backend.features.seller.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

// Validate numbers before conversion so fractional limits cannot be truncated to integers.
public record SubscriptionPlanRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull @Digits(integer = 10, fraction = 2) @PositiveOrZero BigDecimal price,
        @NotNull @Positive @Max(Integer.MAX_VALUE) @Digits(integer = 10, fraction = 0) BigDecimal durationDays,
        @Positive @Max(Integer.MAX_VALUE) @Digits(integer = 10, fraction = 0) BigDecimal requestLimit,
        @Positive @Max(Integer.MAX_VALUE) @Digits(integer = 10, fraction = 0) BigDecimal rateLimitPerMinute,
        @NotNull Boolean isActive
) {}
