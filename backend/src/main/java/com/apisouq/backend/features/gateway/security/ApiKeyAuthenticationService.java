package com.apisouq.backend.features.gateway.security;

import com.apisouq.backend.features.apikey.dto.ApiKeyContext;
import com.apisouq.backend.features.apikey.entity.ApiKeyStatus;
import com.apisouq.backend.features.apikey.errors.ApiKeyLookupException;
import com.apisouq.backend.features.apikey.service.ApiKeyLookupService;
import com.apisouq.backend.features.gateway.error.GatewayException;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApiKeyAuthenticationService {

    private final ApiKeyLookupService apiKeyLookupService;

    public ApiKeyContext authenticate(String rawApiKey) {

        ApiKeyContext context;

        try {

            context = apiKeyLookupService
                    .findByRawKey(rawApiKey)
                    .orElseThrow(this::invalidApiKey);

        } catch (ApiKeyLookupException ex) {

            throw new GatewayException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to verify API key",
                    ex
            );
        }

        if (context.apiKeyStatus() != ApiKeyStatus.ACTIVE) {

            throw invalidApiKey();
        }

        return context;
    }

    private GatewayException invalidApiKey() {

        return new GatewayException(
                HttpStatus.UNAUTHORIZED,
                "Invalid API key",
                null
        );
    }
}