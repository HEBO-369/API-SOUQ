package com.apisouq.backend.features.ratelimit;

import com.apisouq.backend.features.ratelimit.job.QuotaSyncJob;
import com.apisouq.backend.features.ratelimit.support.AbstractRedisIT;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

@SpringBootTest
@Sql(scripts = {"/sql/ratelimit-test-cleanup.sql", "/sql/ratelimit-test-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/ratelimit-test-cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class QuotaSyncJobIT extends AbstractRedisIT {

    @Autowired
    private QuotaSyncJob job;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    private int requestsUsed(int subscriptionId) {
        return jdbcTemplate.queryForObject(
                "SELECT requests_used FROM subscriptions WHERE id = ?", Integer.class, subscriptionId);
    }

    @Test
    void syncOnce_counterInRedis_isWrittenToDatabase() {
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(9302), "42");

        job.syncOnce();

        assertThat(requestsUsed(9302)).isEqualTo(42);
    }

    @Test
    void syncOnce_lowerCounterAfterRedisRestart_neverLowersTheDatabaseValue() {
        // DB has 7, Redis restarted and a fresh counter shows 3
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(9304), "3");

        job.syncOnce();

        assertThat(requestsUsed(9304)).isEqualTo(7);
    }

    @Test
    void syncOnce_nonActiveSubscription_isIgnored() {
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(9306), "500"); // EXPIRED, DB value 5

        job.syncOnce();

        assertThat(requestsUsed(9306)).isEqualTo(5);
    }

    @Test
    void syncOnce_malformedKeyOrValue_isSkippedWithoutFailing() {
        redisTemplate.opsForValue().set("quota:not-a-number", "5");
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(9302), "garbage");
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(9301), "11");

        assertThatCode(() -> job.syncOnce()).doesNotThrowAnyException();

        assertThat(requestsUsed(9301)).isEqualTo(11);
        assertThat(requestsUsed(9302)).isEqualTo(0);
    }

    @Test
    void syncOnce_ignoresRateLimitKeys() {
        redisTemplate.opsForValue().set(RateLimitKeys.rateLimitKey(9301, 1), "99");

        job.syncOnce();

        assertThat(requestsUsed(9301)).isEqualTo(0);
    }
}
