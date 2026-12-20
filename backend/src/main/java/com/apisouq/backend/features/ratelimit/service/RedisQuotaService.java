package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.ratelimit.RateLimitKeys;
import com.apisouq.backend.features.ratelimit.config.RateLimitProperties;
import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.error.RateLimitErrors;
import com.apisouq.backend.features.ratelimit.repository.SubscriptionUsageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisQuotaService implements QuotaService {

    static final long MISSING_KEY = -1L;
    private static final long MIN_TTL_SECONDS = 60L;
    private static final long DEFAULT_TTL_DAYS = 31L;

    static final String RECORD_SCRIPT = """
            if redis.call('EXISTS', KEYS[1]) == 0 then
              return -1
            end
            return redis.call('INCR', KEYS[1])
            """;

    private static final DefaultRedisScript<Long> SCRIPT = new DefaultRedisScript<>(RECORD_SCRIPT, Long.class);

    private final StringRedisTemplate redisTemplate;
    private final SubscriptionUsageRepository usageRepository;
    private final RateLimitProperties properties;
    private final Clock clock;

    @Override
    public boolean hasRemaining(RateLimitContext context) {
        Integer limit = context.requestLimit();
        if (limit == null) {
            return true; // unlimited
        }
        try {
            long used = readOrSeed(context);
            return used < limit;
        } catch (DataAccessException ex) {
            throw RateLimitErrors.unavailable(ex);
        }
    }

    @Override
    public void recordSuccess(RateLimitContext context) {
        if (context.requestLimit() == null) {
            return; // unlimited plan: nothing to count
        }
        String key = RateLimitKeys.quotaKey(context.subscriptionId());
        try {
            Long result = redisTemplate.execute(SCRIPT, List.of(key));
            if (result != null && result == MISSING_KEY) {
                seedFromDatabase(context);
                result = redisTemplate.execute(SCRIPT, List.of(key));
            }
            if (result == null || result == MISSING_KEY) {
                log.warn("Quota increment not recorded for subscription {}", context.subscriptionId());
            }
        } catch (RuntimeException ex) {
            log.warn("Quota increment failed for subscription {}: {}",
                    context.subscriptionId(), ex.getClass().getSimpleName());
        }
    }

    private long readOrSeed(RateLimitContext context) {
        String key = RateLimitKeys.quotaKey(context.subscriptionId());
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            long seeded = seedFromDatabase(context);
            value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                return seeded;
            }
        }
        return Long.parseLong(value);
    }

    private long seedFromDatabase(RateLimitContext context) {
        int dbUsed = usageRepository.findRequestsUsed(context.subscriptionId()).orElse(0);
        redisTemplate.opsForValue().setIfAbsent(
                RateLimitKeys.quotaKey(context.subscriptionId()),
                String.valueOf(dbUsed),
                quotaTtl(context.endDate())
        );
        return dbUsed;
    }

    Duration quotaTtl(LocalDateTime endDate) {
        long seconds;
        if (endDate == null) {
            seconds = Duration.ofDays(DEFAULT_TTL_DAYS).getSeconds();
        } else {
            seconds = Duration.between(LocalDateTime.now(clock), endDate).getSeconds()
                    + properties.getQuotaTtlMargin().getSeconds();
        }
        return Duration.ofSeconds(Math.max(seconds, MIN_TTL_SECONDS));
    }
}
