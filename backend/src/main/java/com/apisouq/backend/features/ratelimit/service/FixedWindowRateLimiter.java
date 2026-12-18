package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.ratelimit.RateLimitKeys;
import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.error.RateLimitErrors;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FixedWindowRateLimiter implements RateLimiter {

    //INCR and EXPIRE in ONE atomic step. TTL < 0 covers both -1 (no expiry) and -2 (missing).
    static final String INCREMENT_SCRIPT = """
            local c = redis.call('INCR', KEYS[1])
            if redis.call('TTL', KEYS[1]) < 0 then
              redis.call('EXPIRE', KEYS[1], tonumber(ARGV[1]))
            end
            return c
            """;

    private static final DefaultRedisScript<Long> SCRIPT = new DefaultRedisScript<>(INCREMENT_SCRIPT, Long.class);

    private final StringRedisTemplate redisTemplate;
    private final Clock clock;

    @Override
    public boolean isAllowed(RateLimitContext context) {
        Integer limit = context.rateLimitPerMinute();
        if (limit == null) {
            return true; // unlimited
        }

        long epochMinute = clock.millis() / RateLimitKeys.WINDOW_MILLIS;
        String key = RateLimitKeys.rateLimitKey(context.subscriptionId(), epochMinute);

        Long count;
        try {
            count = redisTemplate.execute(SCRIPT, List.of(key), String.valueOf(RateLimitKeys.WINDOW_SECONDS));
        } catch (DataAccessException ex) {
            throw RateLimitErrors.unavailable(ex);
        }
        if (count == null) {
            throw RateLimitErrors.unavailable(null);
        }
        return count <= limit;
    }
}
