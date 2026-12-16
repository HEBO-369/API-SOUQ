package com.apisouq.backend.features.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrafficBucketDto {
    private LocalDateTime timestamp;
    private long apiCalls;
    private long errors;
    private BigDecimal avgLatencyMs;
}