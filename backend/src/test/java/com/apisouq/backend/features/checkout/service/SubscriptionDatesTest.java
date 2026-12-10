package com.apisouq.backend.features.checkout.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SubscriptionDatesTest {

    private SubscriptionDateCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new SubscriptionDateCalculator();
    }

    @Test
    void calculateEndDate_thirtyDays_addsExactDays() {
        Instant start = Instant.parse("2026-12-01T10:00:00Z");

        Instant end = calculator.calculateEndDate(start, 30);

        assertEquals(Instant.parse("2026-12-31T10:00:00Z"), end);
    }

    @Test
    void calculateEndDate_crossingYearBoundary_calculatesCorrectly() {
        Instant start = Instant.parse("2026-12-20T12:00:00Z");

        Instant end = calculator.calculateEndDate(start, 30);

        assertEquals(Instant.parse("2027-01-19T12:00:00Z"), end);
    }

    @Test
    void calculateEndDate_oneDay_succeeds() {
        Instant start = Instant.parse("2026-12-01T00:00:00Z");

        Instant end = calculator.calculateEndDate(start, 1);

        assertEquals(Instant.parse("2026-12-02T00:00:00Z"), end);
    }

    @Test
    void calculateEndDate_nullDuration_throwsException() {
        Instant start = Instant.parse("2026-12-01T10:00:00Z");

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateEndDate(start, null));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -30})
    void calculateEndDate_nonPositiveDuration_throwsException(int invalidDays) {
        Instant start = Instant.parse("2026-12-01T10:00:00Z");

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateEndDate(start, invalidDays));
    }

    @Test
    void calculateEndDate_nullStartDate_throwsException() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateEndDate(null, 30));
    }
}