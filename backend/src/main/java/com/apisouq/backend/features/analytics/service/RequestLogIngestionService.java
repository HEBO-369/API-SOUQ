package com.apisouq.backend.features.analytics.service;

import com.apisouq.backend.features.analytics.entity.ApiRequestLog;
import com.apisouq.backend.features.analytics.repository.VendorAnalyticsRepository;
import com.apisouq.backend.features.analytics.repository.ApiRequestLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RequestLogIngestionService {

    private final ApiRequestLogRepository logRepository;
    private final VendorAnalyticsRepository analyticsRepository;

    @Async
    @Transactional
    public void recordGatewayCall(
            Integer buyerId,
            Integer subscriptionId,
            Integer apiKeyId,
            Integer apiId,
            Integer endpointId,
            int statusCode,
            int latencyMs,
            int responseSizeBytes,
            String errorType,
            String countryCode
    ) {
        ApiRequestLog log = ApiRequestLog.builder()
                .buyerId(buyerId)
                .subscriptionId(subscriptionId)
                .apiKeyId(apiKeyId)
                .apiId(apiId)
                .endpointId(endpointId)
                .statusCode(statusCode)
                .latencyMs(latencyMs)
                .responseSizeBytes(responseSizeBytes)
                .errorType(errorType)
                .countryCode(countryCode != null ? countryCode.toUpperCase() : null)
                .build();

        logRepository.save(log);

        boolean isSuccess = statusCode >= 200 && statusCode < 400;
        analyticsRepository.upsertRequestMetrics(apiId, isSuccess, latencyMs, responseSizeBytes);
        logRepository.incrementSubscriptionUsage(subscriptionId);
    }
}