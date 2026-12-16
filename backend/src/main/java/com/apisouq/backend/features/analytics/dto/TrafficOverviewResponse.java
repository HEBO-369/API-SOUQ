package com.apisouq.backend.features.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrafficOverviewResponse {
    // 3 Top Headline KPIs
    private long totalCalls;
    private BigDecimal errorRatePct;
    private BigDecimal avgLatencyMs;

    // Multi-Line Chart Series
    private String granularity; // "minute", "hour", or "day"
    private List<TrafficBucketDto> series;

    // 6 Breakdown Summary Cards
    private long uniqueEndpoints;
    private long uniqueConsumers;
    private long uniqueVersions;
    private long uniqueMethods;
    private long uniqueResponses;
    private long uniqueLocations;
}