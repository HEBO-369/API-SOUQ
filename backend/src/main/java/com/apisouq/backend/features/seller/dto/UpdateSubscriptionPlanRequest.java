package com.apisouq.backend.features.seller.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateSubscriptionPlanRequest(
        @NotBlank(message = "Plan name is required")
        @Size(min = 2, max = 150, message = "Plan name must be between 2 and 150 characters")
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.00", message = "Price cannot be negative")
        @Digits(integer = 10, fraction = 2, message = "Price must have at most 2 decimal places")
        BigDecimal price,

        @NotNull(message = "Duration in days is required")
        @Min(value = 1, message = "Duration must be at least 1 day")
        @Max(value = 3650, message = "Duration cannot exceed 3650 days")
        Integer durationDays,

        @Min(value = 1, message = "Request limit must be at least 1 (or null for unlimited)")
        Integer requestLimit,

        @Min(value = 1, message = "Rate limit per minute must be at least 1 (or null for unlimited)")
        Integer rateLimitPerMinute,

        @NotNull(message = "Active status is required")
        Boolean isActive
) {}