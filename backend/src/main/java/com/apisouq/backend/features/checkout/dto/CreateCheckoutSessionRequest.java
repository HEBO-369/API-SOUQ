package com.apisouq.backend.features.checkout.dto;

import jakarta.validation.constraints.NotNull;

public record CreateCheckoutSessionRequest(@NotNull Integer planId) {}