package com.apisouq.backend.features.checkout.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class SubscriptionDateCalculator {

    public Instant calculateEndDate(Instant startDate, Integer durationDays) {
        if (startDate == null) {
            throw new IllegalArgumentException("Start date is required.");
        }
        if (durationDays == null || durationDays <= 0) {
            throw new IllegalArgumentException("Duration days must be positive.");
        }
        return startDate.plus(durationDays, ChronoUnit.DAYS);
    }
}