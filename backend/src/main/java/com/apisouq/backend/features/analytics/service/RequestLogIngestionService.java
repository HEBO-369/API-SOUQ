package com.apisouq.backend.features.analytics.service;

import com.apisouq.backend.features.analytics.entity.ApiRequestLog;
import com.apisouq.backend.features.analytics.repository.VendorAnalyticsRepository;
import com.apisouq.backend.features.analytics.repository.ApiRequestLogRepository;
import com.apisouq.backend.features.gateway.dto.GatewayRequestLog;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequestLogIngestionService {

    private final ApiRequestLogRepository logRepository;
    private final VendorAnalyticsRepository analyticsRepository;

    @Async
    public void recordGatewayCall(GatewayRequestLog call) {
        try {
            ApiRequestLog requestLog = ApiRequestLog.builder()
                    .requestId(call.requestId())
                    .buyerId(call.buyerId())
                    .subscriptionId(call.subscriptionId())
                    .apiKeyId(call.apiKeyId())
                    .apiId(call.apiId())
                    .endpointId(call.endpointId())
                    .httpMethod(call.httpMethod())
                    .statusCode(call.statusCode())
                    .latencyMs(call.latencyMs())
                    .responseSizeBytes(call.responseSizeBytes())
                    .errorType(call.errorType())
                    .countryCode(call.countryCode())
                    .createdAt(call.startedAt())
                    .build();

            // JpaRepository.save commits before the independent analytics transaction.
            logRepository.save(requestLog);
        } catch (RuntimeException ex) {
            log.warn("Failed to persist gateway request log for requestId={}: {}",
                    call.requestId(), ex.getClass().getSimpleName());
            return;
        }

        try {
            boolean isSuccess = call.errorType() == null && call.statusCode() >= 200 && call.statusCode() < 400;
            analyticsRepository.upsertRequestMetrics(call.apiId(), isSuccess, call.latencyMs(), call.responseSizeBytes());
        } catch (RuntimeException ex) {
            log.warn("Failed to update gateway analytics for requestId={}: {}",
                    call.requestId(), ex.getClass().getSimpleName());
        }
    }
}
