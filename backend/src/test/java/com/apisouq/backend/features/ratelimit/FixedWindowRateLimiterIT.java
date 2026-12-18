package com.apisouq.backend.features.ratelimit;

import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.service.FixedWindowRateLimiter;
import com.apisouq.backend.features.ratelimit.support.AbstractRedisIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Duration;
import java.util.List;
import java.util.Set;

import static com.apisouq.backend.features.ratelimit.support.ConcurrencyTestSupport.runAtSameTime;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class FixedWindowRateLimiterIT extends AbstractRedisIT {

    @Autowired
    private FixedWindowRateLimiter limiter;

    private RateLimitContext ctx(int subscriptionId, Integer ratePerMinute) {
        return new RateLimitContext(subscriptionId, null, ratePerMinute, null);
    }

    @Test
    void isAllowed_100ConcurrentRequestsLimit50_exactly50Allowed() throws Exception {
        List<Boolean> results = runAtSameTime(100, () -> limiter.isAllowed(ctx(9301, 50)));

        assertThat(results.stream().filter(Boolean::booleanValue)).hasSize(50);
        assertThat(results.stream().filter(allowed -> !allowed)).hasSize(50);
    }

    @Test
    void isAllowed_firstCall_setsExpiryOnTheWindowKey() {
        limiter.isAllowed(ctx(9301, 5));

        Set<String> keys = redisTemplate.keys(RateLimitKeys.RATE_LIMIT_PREFIX + "9301:*");
        assertThat(keys).hasSize(1);
        Long ttl = redisTemplate.getExpire(keys.iterator().next());
        assertThat(ttl).isBetween(1L, 60L);
    }

    @Test
    void isAllowed_differentSubscriptions_haveIndependentCounters() {
        assertThat(limiter.isAllowed(ctx(9301, 1))).isTrue();
        assertThat(limiter.isAllowed(ctx(9301, 1))).isFalse();
        assertThat(limiter.isAllowed(ctx(9302, 1))).isTrue();
    }

    @Test
    void isAllowed_nullLimit_neverCreatesAKey() {
        for (int i = 0; i < 20; i++) {
            assertThat(limiter.isAllowed(ctx(9301, null))).isTrue();
        }
        assertThat(redisTemplate.keys(RateLimitKeys.RATE_LIMIT_PREFIX + "*")).isEmpty();
    }

    @Test
    void windowKey_alwaysHasAnExpiry_evenIfTtlWasLost() {
        String key = RateLimitKeys.rateLimitKey(9301, System.currentTimeMillis() / 60_000);
        redisTemplate.opsForValue().set(key, "0");
        assertThat(redisTemplate.getExpire(key)).isEqualTo(-1L);

        limiter.isAllowed(ctx(9301, 5));
        assertThat(redisTemplate.getExpire(key)).isBetween(1L, 60L);
        assertThat(Duration.ofSeconds(redisTemplate.getExpire(key))).isLessThanOrEqualTo(Duration.ofSeconds(60));
    }
}
