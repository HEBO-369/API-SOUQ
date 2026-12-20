package com.apisouq.backend.features.apikey.service;

import com.apisouq.backend.features.apikey.dto.ApiKeyContext;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ApiKeyCacheService {

    private static final String CACHE_PREFIX = "apikey:auth:";

    private final StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper;

    @Value("${apisouq.cache.api-key.ttl:60s}")
    private Duration ttl;

    public Optional<ApiKeyContext> get(String keyHash) {

        String json = redisTemplate.opsForValue()
                .get(buildKey(keyHash));

        if (json == null) {
            return Optional.empty();
        }

        ApiKeyContext context = objectMapper.readValue(
                json,
                ApiKeyContext.class
        );

        return Optional.of(context);
    }

    public void put(
            String keyHash,
            ApiKeyContext context
    ) {

        String json = objectMapper.writeValueAsString(context);

        redisTemplate.opsForValue().set(
                buildKey(keyHash),
                json,
                ttl
        );
    }

    public void evict(String keyHash) {

        redisTemplate.delete(buildKey(keyHash));
    }

    private String buildKey(String keyHash) {

        return CACHE_PREFIX + keyHash;
    }
}