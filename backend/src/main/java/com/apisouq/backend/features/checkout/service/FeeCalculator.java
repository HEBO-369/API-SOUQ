package com.apisouq.backend.features.checkout.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class FeeCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final BigDecimal feePercentage;
    private final BigDecimal minimumPrice;

    public FeeCalculator(BigDecimal feePercentage, BigDecimal minimumPrice) {
        this.feePercentage = Objects.requireNonNull(feePercentage, "feePercentage must not be null");
        this.minimumPrice = Objects.requireNonNull(minimumPrice, "minimumPrice must not be null");

        if (this.feePercentage.compareTo(BigDecimal.ZERO) < 0
                || this.feePercentage.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("feePercentage must be a decimal fraction between 0 and 1");
        }
        if (this.minimumPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("minimumPrice must be greater than zero");
        }
    }

    public FeeBreakdown calculate(BigDecimal price) {
        if (price == null || price.compareTo(minimumPrice) < 0) {
            throw new IllegalArgumentException(
                    "Price must be at least " + minimumPrice.toPlainString()
            );
        }

        BigDecimal normalizedTotal = price.setScale(MONEY_SCALE, ROUNDING);
        BigDecimal platformFee = normalizedTotal
                .multiply(feePercentage)
                .setScale(MONEY_SCALE, ROUNDING);
        BigDecimal sellerAmount = normalizedTotal.subtract(platformFee);

        long totalCents = toCents(normalizedTotal);
        long feeCents = toCents(platformFee);

        return new FeeBreakdown(platformFee, sellerAmount, totalCents, feeCents);
    }

    private long toCents(BigDecimal amount) {
        return amount.multiply(HUNDRED)
                .setScale(0, ROUNDING)
                .longValueExact();
    }
}