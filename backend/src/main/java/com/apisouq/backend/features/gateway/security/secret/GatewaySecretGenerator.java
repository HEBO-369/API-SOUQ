package com.apisouq.backend.features.gateway.security.secret;


import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
public class GatewaySecretGenerator {

    private static final int SECRET_LENGTH = 32;

    private final SecureRandom secureRandom =
            new SecureRandom();

    public String generate(String slug) {
        if (slug == null || slug.isBlank()) {
            throw new IllegalArgumentException(
                    "Project slug is required"
            );
        }
        byte[] bytes = new byte[SECRET_LENGTH];

        secureRandom.nextBytes(bytes);

        String randomPart = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
        return "gs_" + slug + "_" + randomPart;
    }
}