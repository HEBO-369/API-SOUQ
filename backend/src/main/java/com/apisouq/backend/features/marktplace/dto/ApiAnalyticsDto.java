package com.apisouq.backend.features.marktplace.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApiAnalyticsDto(
        Long totalRequests,
        BigDecimal successRate,
        BigDecimal averageLatencyMs,
        LocalDateTime lastUpdatedAt
) {}
