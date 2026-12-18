package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.gateway.error.GatewayException;
import com.apisouq.backend.features.ratelimit.RateLimitKeys;
import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class FixedWindowRateLimiterTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:30Z");
    private static final String EXPECTED_KEY =
            RateLimitKeys.rateLimitKey(42, NOW.toEpochMilli() / 60_000);

    private StringRedisTemplate redisTemplate;
    private FixedWindowRateLimiter limiter;

    @BeforeEach
    void setUp() {
        redisTemplate = mock(StringRedisTemplate.class);
        limiter = new FixedWindowRateLimiter(redisTemplate, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private RateLimitContext context(Integer rateLimit) {
        return new RateLimitContext(42, 1000, rateLimit, null);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void redisReturns(Long count) {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of(EXPECTED_KEY)), eq("60")))
                .thenReturn(count);
    }

    @ParameterizedTest
    @CsvSource({"1,5,true", "5,5,true", "6,5,false", "100,5,false"})
    void isAllowed_countComparedToLimit_expectedResult(long count, int limit, boolean expected) {
        redisReturns(count);

        assertThat(limiter.isAllowed(context(limit))).isEqualTo(expected);
    }

    @Test
    void isAllowed_nullLimit_allowedWithoutTouchingRedis() {
        assertThat(limiter.isAllowed(context(null))).isTrue();

        verifyNoInteractions(redisTemplate);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void isAllowed_redisFailure_throws503() {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of(EXPECTED_KEY)), eq("60")))
                .thenThrow(new RedisConnectionFailureException("down"));

        assertThatThrownBy(() -> limiter.isAllowed(context(5)))
                .isInstanceOf(GatewayException.class)
                .extracting(e -> ((GatewayException) e).getStatus())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void isAllowed_nullScriptResult_throws503() {
        redisReturns(null);

        assertThatThrownBy(() -> limiter.isAllowed(context(5)))
                .isInstanceOf(GatewayException.class)
                .extracting(e -> ((GatewayException) e).getStatus())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void rateLimitKey_sameMinuteDifferentMinute_differentKeys() {
        assertThat(RateLimitKeys.rateLimitKey(42, 100)).isEqualTo("ratelimit:42:100");
        assertThat(RateLimitKeys.rateLimitKey(42, 101)).isNotEqualTo(RateLimitKeys.rateLimitKey(42, 100));
    }
}
