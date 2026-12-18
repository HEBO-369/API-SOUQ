package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.gateway.error.GatewayException;
import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.error.RateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RequestLimitGuardTest {

    private static final RateLimitContext CTX = new RateLimitContext(42, 10, 5, null);

    private QuotaService quotaService;
    private RateLimiter rateLimiter;

    @BeforeEach
    void setUp() {
        quotaService = mock(QuotaService.class);
        rateLimiter = mock(RateLimiter.class);
    }

    private RequestLimitGuard guardAt(String instant) {
        return new RequestLimitGuard(quotaService, rateLimiter, Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
    }

    @Test
    void checkBeforeForward_bothAllowed_noException() {
        when(quotaService.hasRemaining(CTX)).thenReturn(true);
        when(rateLimiter.isAllowed(CTX)).thenReturn(true);

        assertThatCode(() -> guardAt("2026-12-16T10:00:00Z").checkBeforeForward(CTX)).doesNotThrowAnyException();
    }

    @Test
    void checkBeforeForward_quotaExhausted_throws429WithoutRetryAfterAndNeverTouchesRateLimiter() {
        when(quotaService.hasRemaining(CTX)).thenReturn(false);

        assertThatThrownBy(() -> guardAt("2026-12-16T10:00:00Z").checkBeforeForward(CTX))
                .isInstanceOf(GatewayException.class)
                .isNotInstanceOf(RateLimitExceededException.class)
                .extracting(e -> ((GatewayException) e).getStatus())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
        verifyNoInteractions(rateLimiter);
    }

    @Test
    void checkBeforeForward_rateLimitExceeded_throwsRateLimitExceededWith429() {
        when(quotaService.hasRemaining(CTX)).thenReturn(true);
        when(rateLimiter.isAllowed(CTX)).thenReturn(false);

        assertThatThrownBy(() -> guardAt("2026-12-16T10:00:00Z").checkBeforeForward(CTX))
                .isInstanceOf(RateLimitExceededException.class)
                .extracting(e -> ((GatewayException) e).getStatus())
                .isEqualTo(HttpStatus.TOO_MANY_REQUESTS);
    }

    @ParameterizedTest
    @CsvSource({
            "2026-12-16T10:00:00Z,60",
            "2026-12-16T10:00:01Z,59",
            "2026-12-16T10:00:30Z,30",
            "2026-12-16T10:00:59Z,1"
    })
    void secondsUntilWindowEnds_positionInMinute_expectedSeconds(String instant, long expected) {
        assertThat(guardAt(instant).secondsUntilWindowEnds()).isEqualTo(expected);
    }

    @Test
    void checkBeforeForward_rateLimitExceeded_retryAfterMatchesClock() {
        when(quotaService.hasRemaining(CTX)).thenReturn(true);
        when(rateLimiter.isAllowed(CTX)).thenReturn(false);

        assertThatThrownBy(() -> guardAt("2026-12-16T10:00:45Z").checkBeforeForward(CTX))
                .isInstanceOfSatisfying(RateLimitExceededException.class,
                        e -> assertThat(e.getRetryAfterSeconds()).isEqualTo(15));
    }

    @ParameterizedTest
    @ValueSource(ints = {200, 201, 204, 299})
    void recordAfterResponse_2xx_recordsSuccess(int status) {
        guardAt("2026-12-16T10:00:00Z").recordAfterResponse(CTX, status);

        verify(quotaService).recordSuccess(CTX);
    }

    @ParameterizedTest
    @ValueSource(ints = {199, 300, 301, 400, 404, 429, 500, 502, 504})
    void recordAfterResponse_non2xx_doesNotRecord(int status) {
        guardAt("2026-12-16T10:00:00Z").recordAfterResponse(CTX, status);

        verify(quotaService, never()).recordSuccess(CTX);
    }
}
