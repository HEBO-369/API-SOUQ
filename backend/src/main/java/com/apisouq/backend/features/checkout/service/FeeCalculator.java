package com.apisouq.backend.features.checkout.service;

import java.math.BigDecimal;

public class FeeCalculator {

    private final BigDecimal feePercentage;
    private final BigDecimal minimumPrice;

    public FeeCalculator(BigDecimal feePercentage, BigDecimal minimumPrice) {
        this.feePercentage = feePercentage;
        this.minimumPrice = minimumPrice;
    }

    public FeeBreakdown calculate(BigDecimal price) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}