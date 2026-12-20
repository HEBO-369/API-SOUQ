package com.apisouq.backend.features.checkout.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RawApiKeyRedisStore {

    private static final String KEY_PREFIX = "subscription:raw-api-key:";

    private static final DefaultRedisScript<String> ATOMIC_GET_AND_DELETE_SCRIPT = createGetDelScript();

    private final StringRedisTemplate redisTemplate;

    @Value("${apisouq.api-key.retrieval-ttl-hours:168}")
    private long retrievalTtlHours;

    public void store(Integer subscriptionId, String rawApiKey) {
        if (subscriptionId == null || rawApiKey == null || rawApiKey.isBlank()) {
            throw new IllegalArgumentException("Subscription ID and API key must be provided.");
        }
        Duration ttl = Duration.ofHours(Math.max(1L, retrievalTtlHours));
        redisTemplate.opsForValue().set(buildKey(subscriptionId), rawApiKey, ttl);
    }

    public boolean exists(Integer subscriptionId) {
        if (subscriptionId == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(buildKey(subscriptionId)));
        } catch (DataAccessException ex) {
            log.warn("Could not check raw API key availability for subscription {}: {}",
                    subscriptionId, ex.getClass().getSimpleName());
            return false;
        }
    }

    public Optional<String> consumeAtomically(Integer subscriptionId) {
        if (subscriptionId == null) {
            return Optional.empty();
        }
        String rawKey = redisTemplate.execute(
                ATOMIC_GET_AND_DELETE_SCRIPT,
                List.of(buildKey(subscriptionId))
        );
        return Optional.ofNullable(rawKey);
    }

    public void deleteQuietly(Integer subscriptionId) {
        if (subscriptionId == null) {
            return;
        }
        try {
            redisTemplate.delete(buildKey(subscriptionId));
        } catch (DataAccessException ex) {
            log.warn("Could not delete raw API key entry for subscription {} during cleanup: {}",
                    subscriptionId, ex.getClass().getSimpleName());
        }
    }

    private String buildKey(Integer subscriptionId) {
        return KEY_PREFIX + subscriptionId;
    }

    private static DefaultRedisScript<String> createGetDelScript() {
        DefaultRedisScript<String> script = new DefaultRedisScript<>();
        script.setScriptText("""
                local val = redis.call('GET', KEYS[1])
                if val then
                    redis.call('DEL', KEYS[1])
                end
                return val
                """);
        script.setResultType(String.class);
        return script;
    }
}
