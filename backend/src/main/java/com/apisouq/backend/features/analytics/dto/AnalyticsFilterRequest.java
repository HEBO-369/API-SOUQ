package com.apisouq.backend.features.analytics.dto;

import lombok.Data;

@Data
public class AnalyticsFilterRequest {
    private String range = "7d";          // 1h, 3h, 12h, 24h, 7d, 30d, 90d
    private String timezone = "UTC";      // e.g., UTC, Africa/Cairo, America/New_York
    private Integer endpointId;
    private Integer buyerId;
    private String method;                // GET, POST, PUT, DELETE, etc.
    private Integer statusCode;
    private String countryCode;           // e.g., EG, US, DE
}