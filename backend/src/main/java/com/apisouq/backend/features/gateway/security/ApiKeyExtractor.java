package com.apisouq.backend.features.gateway.security;

import com.apisouq.backend.features.gateway.error.GatewayException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ApiKeyExtractor {

    public static final String API_KEY_HEADER = "X-API-Key";

    public String extract(HttpHeaders headers) {

        List<String> values = headers.get(API_KEY_HEADER);

        if (values == null || values.size() != 1) {
            throw invalidApiKey();
        }

        String apiKey = values.getFirst();

        if (apiKey == null
                || apiKey.isBlank()
                || apiKey.length() > 256
                || apiKey.contains(",")
                || apiKey.chars().anyMatch(Character::isWhitespace)) {

            throw invalidApiKey();
        }

        return apiKey;
    }

    private GatewayException invalidApiKey() {

        return new GatewayException(
                HttpStatus.UNAUTHORIZED,
                "Missing or invalid API key",
                null
        );
    }
}