package com.apisouq.backend.features.ratelimit;

import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.service.RedisQuotaService;
import com.apisouq.backend.features.ratelimit.support.AbstractRedisIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static com.apisouq.backend.features.ratelimit.support.ConcurrencyTestSupport.runAtSameTime;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Sql(scripts = {"/sql/ratelimit-test-cleanup.sql", "/sql/ratelimit-test-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/ratelimit-test-cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RedisQuotaServiceIT extends AbstractRedisIT {

    private static final int SUB_USED_7_OF_10 = 9304;
    private static final int SUB_QUOTA_2 = 9302;

    @Autowired
    private RedisQuotaService quotaService;

    private RateLimitContext ctx(int subscriptionId, Integer limit) {
        return new RateLimitContext(subscriptionId, limit, null,
                LocalDateTime.now(ZoneOffset.UTC).plusDays(7));
    }

    private String counter(int subscriptionId) {
        return redisTemplate.opsForValue().get(RateLimitKeys.quotaKey(subscriptionId));
    }

    @Test
    void recordSuccess_100ConcurrentCalls_noLostIncrements() throws Exception {
        RateLimitContext context = ctx(SUB_QUOTA_2, 1000);
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(SUB_QUOTA_2), "0");

        runAtSameTime(100, () -> {
            quotaService.recordSuccess(context);
            return null;
        });

        assertThat(counter(SUB_QUOTA_2)).isEqualTo("100");
    }

    @Test
    void hasRemaining_keyMissing_seedsFromDatabaseValue() {
        assertThat(counter(SUB_USED_7_OF_10)).isNull();

        assertThat(quotaService.hasRemaining(ctx(SUB_USED_7_OF_10, 10))).isTrue();

        assertThat(counter(SUB_USED_7_OF_10)).isEqualTo("7");
        assertThat(redisTemplate.getExpire(RateLimitKeys.quotaKey(SUB_USED_7_OF_10))).isGreaterThan(60L);
    }

    @Test
    void hasRemaining_afterRedisRestart_dbCountStillEnforced() {
        // 7 used in the DB, quota 7 -> exhausted even though Redis has no key (restart)
        assertThat(quotaService.hasRemaining(ctx(SUB_USED_7_OF_10, 7))).isFalse();
    }

    @Test
    void recordSuccess_keyMissing_seedsFromDatabaseThenIncrements() {
        quotaService.recordSuccess(ctx(SUB_USED_7_OF_10, 10));
        assertThat(counter(SUB_USED_7_OF_10)).isEqualTo("8");
    }

    @Test
    void seeding_neverOverwritesAnExistingCounter() {
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(SUB_USED_7_OF_10), "9");

        quotaService.hasRemaining(ctx(SUB_USED_7_OF_10, 10)); // DB says 7, Redis says 9

        assertThat(counter(SUB_USED_7_OF_10)).isEqualTo("9");
        assertThat(quotaService.hasRemaining(ctx(SUB_USED_7_OF_10, 10))).isTrue();
        assertThat(quotaService.hasRemaining(ctx(SUB_USED_7_OF_10, 9))).isFalse();
    }

    @Test
    void unlimitedPlan_neverCreatesQuotaKey() {
        assertThat(quotaService.hasRemaining(ctx(9303, null))).isTrue();
        quotaService.recordSuccess(ctx(9303, null));

        assertThat(counter(9303)).isNull();
    }
}
