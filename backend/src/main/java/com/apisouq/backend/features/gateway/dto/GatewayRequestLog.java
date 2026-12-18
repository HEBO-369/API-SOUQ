package com.apisouq.backend.features.gateway.dto;

import java.time.LocalDateTime;

/**
 * Metadata for one provider exchange. Never retain the request, headers, URL or body.
 * The provider status takes precedence, even when reading its response fails.
 * Without an HTTP response, use the gateway status (504 for a timeout, otherwise 502)
 * and zero bytes. A provider returning 502 or 504 has error type UPSTREAM_ERROR.
 */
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
    public static class Builder {
        public void failure(int fallbackStatus, String type) {
            if (statusCode == 0) {
                statusCode = fallbackStatus;
            }
            errorType = type;
        }
    }
}
