package com.apisouq.backend.features.gateway.dto;

import java.time.LocalDateTime;

/** Metadata for one provider exchange. Never retain the request, headers, URL or body. */
@lombok.Builder(builderClassName = "Builder")
public record GatewayRequestLog(
        String requestId,
        Integer buyerId,
        Integer subscriptionId,
        Integer apiKeyId,
        Integer apiId,
        Integer endpointId,
        String httpMethod,
        int statusCode,
        int latencyMs,
        int responseSizeBytes,
        String errorType,
        String countryCode,
        LocalDateTime startedAt
) {
}
