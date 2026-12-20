package com.apisouq.backend.features.bounty.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BountyRequest(
        @NotBlank(message = "Title is required")
        @Size(min = 5, max = 255, message = "Title must be between 5 and 255 characters")
        String title,

        @NotBlank(message = "Requirements are required")
        @Size(min = 20, max = 5000, message = "Requirements must be between 20 and 5000 characters")
        String requirements,

        @DecimalMin(value = "1", message = "Reward amount must be at least 1 USD")
        @DecimalMax(value = "1000000", message = "Reward amount must not exceed 1,000,000 USD")
        @Digits(integer = 7, fraction = 2, message = "Reward amount must have at most 2 decimal places")
        @NotNull(message = "Reward amount is required")
        BigDecimal rewardAmount
) {
    public BountyRequest {
        title = title == null ? null : title.trim();
        requirements = requirements == null ? null : requirements.trim();
    }
}
