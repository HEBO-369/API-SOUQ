package com.apisouq.backend.features.analytics.service;

import com.apisouq.backend.features.analytics.entity.ApiRequestLog;
import com.apisouq.backend.features.analytics.repository.VendorAnalyticsRepository;
import com.apisouq.backend.features.analytics.repository.ApiRequestLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequestLogIngestionService {

    private final ApiRequestLogRepository logRepository;
    private final VendorAnalyticsRepository analyticsRepository;

    @Async
    @Transactional
    public void recordGatewayCall(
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
            String countryCode
    ) {
        try {
            ApiRequestLog requestLog = ApiRequestLog.builder()
                    .requestId(requestId)
                    .buyerId(buyerId)
                    .subscriptionId(subscriptionId)
                    .apiKeyId(apiKeyId)
                    .apiId(apiId)
                    .endpointId(endpointId)
                    .httpMethod(httpMethod != null ? httpMethod.toUpperCase() : null)
                    .statusCode(statusCode)
                    .latencyMs(latencyMs)
                    .responseSizeBytes(responseSizeBytes)
                    .errorType(errorType)
                    .countryCode(countryCode != null ? countryCode.toUpperCase() : null)
                    .build();

            logRepository.save(requestLog);

            boolean isSuccess = statusCode >= 200 && statusCode < 400;
            analyticsRepository.upsertRequestMetrics(apiId, isSuccess, latencyMs, responseSizeBytes);
        } catch (Exception ex) {
            log.warn("Failed to persist gateway request log for requestId={}: {}",
                    requestId, ex.getClass().getSimpleName());
        }
    }
}