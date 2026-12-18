package com.apisouq.backend.features.ratelimit.error;

import com.apisouq.backend.common.exception.ApiExceptionHandler;
import com.apisouq.backend.features.gateway.error.GatewayException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitExceptionHandlerTest {

    private ApiExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new ApiExceptionHandler();
    }

    @Test
    void handleRateLimitExceeded_returns429WithRetryAfterHeader() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleRateLimitExceeded(new RateLimitExceededException(17));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getHeaders().getFirst(HttpHeaders.RETRY_AFTER)).isEqualTo("17");
        assertThat(response.getBody()).containsEntry("status", 429);
    }

    @Test
    void handleGatewayException_quotaExceeded_returns429WithoutRetryAfter() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleGatewayException(RateLimitErrors.quotaExceeded());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        assertThat(response.getHeaders().containsHeader(HttpHeaders.RETRY_AFTER)).isFalse();
    }

    @Test
    void handleGatewayException_redisUnavailable_returns503() {
        GatewayException ex = RateLimitErrors.unavailable(new RuntimeException("redis"));

        ResponseEntity<Map<String, Object>> response = handler.handleGatewayException(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).containsEntry("status", 503);
    }
}
