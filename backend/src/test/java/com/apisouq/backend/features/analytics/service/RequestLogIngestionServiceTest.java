package com.apisouq.backend.features.analytics.service;

import com.apisouq.backend.features.analytics.entity.ApiRequestLog;
import com.apisouq.backend.features.analytics.repository.ApiRequestLogRepository;
import com.apisouq.backend.features.analytics.repository.VendorAnalyticsRepository;
import com.apisouq.backend.features.gateway.dto.GatewayRequestLog;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RequestLogIngestionServiceTest {
    private final ApiRequestLogRepository logs = mock(ApiRequestLogRepository.class);
    private final VendorAnalyticsRepository metrics = mock(VendorAnalyticsRepository.class);
    private final RequestLogIngestionService service = new RequestLogIngestionService(logs, metrics);

    private GatewayRequestLog call(String error) {
        return new GatewayRequestLog("id", 1, 2, 3, 4, 5, "GET", 200, 12, 0, error, null,
                LocalDateTime.of(2026, 1, 2, 3, 4));
    }

    @Test
    void persistenceFailureSkipsAggregateUpdate() {
        when(logs.save(any())).thenThrow(new DataAccessResourceFailureException("unavailable"));
        assertThatCode(() -> service.recordGatewayCall(call(null))).doesNotThrowAnyException();
        verifyNoInteractions(metrics);
    }

    @Test
    void metricsFailureDoesNotRepeatTheInsert() {
        doThrow(new DataAccessResourceFailureException("unavailable"))
                .when(metrics).upsertRequestMetrics(4, true, 12, 0);

        assertThatCode(() -> service.recordGatewayCall(call(null))).doesNotThrowAnyException();

        var order = inOrder(logs, metrics);
        order.verify(logs).save(any(ApiRequestLog.class));
        order.verify(metrics).upsertRequestMetrics(4, true, 12, 0);
        verifyNoMoreInteractions(logs, metrics);
    }

    @Test
    void incompleteBodyWithSuccessfulHttpStatusCountsAsFailure() {
        service.recordGatewayCall(call("TIMEOUT"));
        verify(metrics).upsertRequestMetrics(4, false, 12, 0);
    }
}
