package com.apisouq.backend.features.checkout.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FeeCalculatorTest {

    private FeeCalculator feeCalculator;

    @BeforeEach
    void setUp() {
        // 10% platform fee, $5.00 minimum price
        feeCalculator = new FeeCalculator(new BigDecimal("0.10"), new BigDecimal("5.00"));
    }

    @Test
    void calculate_validPrice_returnsExactFeeAndCents() {
        FeeBreakdown result = feeCalculator.calculate(new BigDecimal("100.00"));

        assertEquals(new BigDecimal("10.00"), result.platformFee());
        assertEquals(new BigDecimal("90.00"), result.sellerAmount());
        assertEquals(10000L, result.totalCents());
        assertEquals(1000L, result.feeCents());
    }

    @Test
    void calculate_priceRequiringRounding_roundsHalfUp() {
        // 10% of $19.99 = 1.999 -> rounds to $2.00, seller gets $17.99
        FeeBreakdown result = feeCalculator.calculate(new BigDecimal("19.99"));

        assertEquals(new BigDecimal("2.00"), result.platformFee());
        assertEquals(new BigDecimal("17.99"), result.sellerAmount());
        assertEquals(1999L, result.totalCents());
        assertEquals(200L, result.feeCents());
    }

    @Test
    void calculate_exactMinimumPrice_succeeds() {
        FeeBreakdown result = feeCalculator.calculate(new BigDecimal("5.00"));

        assertEquals(new BigDecimal("0.50"), result.platformFee());
        assertEquals(new BigDecimal("4.50"), result.sellerAmount());
        assertEquals(500L, result.totalCents());
        assertEquals(50L, result.feeCents());
    }

    @ParameterizedTest
    @ValueSource(strings = {"4.99", "0.00", "-10.00"})
    void calculate_belowMinimumOrNonPositive_throwsException(String invalidPrice) {
        assertThrows(IllegalArgumentException.class,
                () -> feeCalculator.calculate(new BigDecimal(invalidPrice)));
    }

    @Test
    void calculate_nullPrice_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> feeCalculator.calculate(null));
    }
}