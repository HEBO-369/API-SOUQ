package com.apisouq.backend.features.checkout.service;

import java.math.BigDecimal;

public record FeeBreakdown(
        BigDecimal platformFee,
        BigDecimal sellerAmount,
        long totalCents,
        long feeCents
) {}