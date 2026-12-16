package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.gateway.error.GatewayException;
import com.apisouq.backend.features.ratelimit.RateLimitKeys;
import com.apisouq.backend.features.ratelimit.config.RateLimitProperties;
import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.repository.SubscriptionUsageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.dao.QueryTimeoutException;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.http.HttpStatus;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class RedisQuotaServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-16T10:00:00Z");
    private static final LocalDateTime NOW_LDT = LocalDateTime.ofInstant(NOW, ZoneOffset.UTC);
    private static final String KEY = RateLimitKeys.quotaKey(42);

    private StringRedisTemplate redisTemplate;
    private ValueOperations<String, String> valueOps;
    private SubscriptionUsageRepository usageRepository;
    private RedisQuotaService service;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        redisTemplate = mock(StringRedisTemplate.class);
        valueOps = mock(ValueOperations.class);
        usageRepository = mock(SubscriptionUsageRepository.class);
        when(redisTemplate.opsForValue()).thenReturn(valueOps);
        service = new RedisQuotaService(
                redisTemplate, usageRepository, new RateLimitProperties(), Clock.fixed(NOW, ZoneOffset.UTC));
    }

    private RateLimitContext context(Integer limit) {
        return new RateLimitContext(42, limit, 100, NOW_LDT.plusDays(10));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void incrementReturns(Long first, Long... more) {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of(KEY)))).thenReturn(first, more);
    }

    @ParameterizedTest
    @CsvSource({"0,10,true", "9,10,true", "10,10,false", "11,10,false"})
    void hasRemaining_usedComparedToLimit_expectedResult(String used, int limit, boolean expected) {
        when(valueOps.get(KEY)).thenReturn(used);

        assertThat(service.hasRemaining(context(limit))).isEqualTo(expected);
    }

    @Test
    void hasRemaining_nullLimit_trueWithoutTouchingRedis() {
        assertThat(service.hasRemaining(context(null))).isTrue();

        verifyNoInteractions(redisTemplate, usageRepository);
    }

    @Test
    void hasRemaining_missingKey_seedsFromDatabaseWithSetIfAbsent() {
        when(valueOps.get(KEY)).thenReturn(null, "7");
        when(usageRepository.findRequestsUsed(42)).thenReturn(Optional.of(7));

        assertThat(service.hasRemaining(context(10))).isTrue();

        verify(valueOps).setIfAbsent(eq(KEY), eq("7"), any(Duration.class));
    }

    @Test
    void hasRemaining_missingKeyAndDbAlreadyAtLimit_false() {
        when(valueOps.get(KEY)).thenReturn(null, "10");
        when(usageRepository.findRequestsUsed(42)).thenReturn(Optional.of(10));

        assertThat(service.hasRemaining(context(10))).isFalse();
    }

    @Test
    void hasRemaining_redisFailure_throws503() {
        when(valueOps.get(KEY)).thenThrow(new RedisConnectionFailureException("down"));

        assertThatThrownBy(() -> service.hasRemaining(context(10)))
                .isInstanceOf(GatewayException.class)
                .extracting(e -> ((GatewayException) e).getStatus())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void hasRemaining_databaseFailureWhileSeeding_throws503() {
        when(valueOps.get(KEY)).thenReturn(null);
        when(usageRepository.findRequestsUsed(42)).thenThrow(new QueryTimeoutException("db down"));

        assertThatThrownBy(() -> service.hasRemaining(context(10)))
                .isInstanceOf(GatewayException.class)
                .extracting(e -> ((GatewayException) e).getStatus())
                .isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    void recordSuccess_existingKey_incrementsOnce() {
        incrementReturns(5L);

        service.recordSuccess(context(10));

        verify(usageRepository, never()).findRequestsUsed(any());
    }

    @Test
    void recordSuccess_nullLimit_doesNothing() {
        service.recordSuccess(context(null));

        verifyNoInteractions(redisTemplate, usageRepository);
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void recordSuccess_missingKey_seedsFromDatabaseThenIncrementsAgain() {
        incrementReturns(-1L, 8L);
        when(usageRepository.findRequestsUsed(42)).thenReturn(Optional.of(7));

        service.recordSuccess(context(10));
        verify(valueOps).setIfAbsent(eq(KEY), eq("7"), any(Duration.class));
        verify(redisTemplate, times(2)).execute(any(RedisScript.class), eq(List.of(KEY)));
    }

    @Test
    @SuppressWarnings({"unchecked", "rawtypes"})
    void recordSuccess_redisFailure_isSwallowed() {
        when(redisTemplate.execute(any(RedisScript.class), eq(List.of(KEY))))
                .thenThrow(new RedisConnectionFailureException("down"));

        assertThatCode(() -> service.recordSuccess(context(10))).doesNotThrowAnyException();
    }

    @Test
    void recordSuccess_nullScriptResult_isSwallowed() {
        incrementReturns((Long) null);
        assertThatCode(() -> service.recordSuccess(context(10))).doesNotThrowAnyException();
    }


    @Test
    void quotaTtl_endDateInFuture_untilEndPlusOneDayMargin() {
        Duration ttl = service.quotaTtl(NOW_LDT.plusDays(30));
        assertThat(ttl).isEqualTo(Duration.ofDays(31));
    }

    @ParameterizedTest
    @CsvSource({"-10", "-1", "0"})
    void quotaTtl_endDateLongPassed_neverBelowOneMinute(long daysFromNow) {
        Duration ttl = service.quotaTtl(NOW_LDT.plusDays(daysFromNow).minusDays(5));

        assertThat(ttl).isEqualTo(Duration.ofSeconds(60));
    }

    @Test
    void quotaTtl_nullEndDate_usesDefault() {
        assertThat(service.quotaTtl(null)).isEqualTo(Duration.ofDays(31));
    }
}
