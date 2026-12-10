package com.apisouq.backend.features.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequestLogResponse {
    private Long id;
    private LocalDateTime createdAt;
    private String consumerUsername;
    private String endpointPath;
    private String apiVersion;
    private String httpMethod;
    private Integer statusCode;
    private String countryCode;
    private Integer latencyMs;
    private String errorType;
}