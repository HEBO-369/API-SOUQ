package com.apisouq.backend.features.seller.dto;

import jakarta.validation.constraints.NotNull;

public record SubscriptionPlanStatusRequest(@NotNull Boolean isActive) {}
