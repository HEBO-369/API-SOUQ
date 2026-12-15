package com.apisouq.backend.features.apikey.service;

import com.apisouq.backend.features.apikey.dto.ApiKeyContext;
import com.apisouq.backend.features.apikey.errors.ApiKeyLookupException;
import com.apisouq.backend.features.apikey.repository.ApiKeyRepository;
import com.apisouq.backend.features.apikey.mapper.ApiKeyContextMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiKeyLookupServiceImpl
        implements ApiKeyLookupService {

    private final ApiKeyHasher apiKeyHasher;

    private final ApiKeyCacheService apiKeyCacheService;

    private final ApiKeyRepository apiKeyRepository;

    private final ApiKeyContextMapper apiKeyContextMapper;

    @Override
    public Optional<ApiKeyContext> findByRawKey(String rawApiKey) {

        if (rawApiKey == null || rawApiKey.isBlank()) {
            return Optional.empty();
        }

        // 1. Hash API key
        String keyHash = apiKeyHasher.hash(rawApiKey);

        // 2. Search Redis
        Optional<ApiKeyContext> cachedContext =
                apiKeyCacheService.get(keyHash);

        // 3. Cache hit
        if (cachedContext.isPresent()) {

            log.debug("API key authentication cache hit");

            return cachedContext;
        }

        log.debug("API key authentication cache miss");

        // 4. Search PostgreSQL
        Optional<ApiKeyContext> databaseContext;

        try {

            databaseContext = apiKeyRepository
                    .findByKeyHash(keyHash)
                    .map(apiKeyContextMapper::toContext);

        } catch (DataAccessException ex) {

            throw new ApiKeyLookupException(
                    "Unable to retrieve API key information",
                    ex
            );
        }

        // 5. Store in Redis
        databaseContext.ifPresent(context ->
                apiKeyCacheService.put(keyHash, context)
        );

        // 6. Return context
        return databaseContext;
    }
}