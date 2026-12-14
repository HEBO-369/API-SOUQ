package com.apisouq.backend.features.gateway.service;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@Component
public class HeaderPolicy {

    private static final Set<String> BLOCKED_HEADERS = Set.of(
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailer",
            "transfer-encoding",
            "upgrade",
            "host",
            "content-length"
    );

    private static final Set<String> BLOCKED_REQUEST_HEADERS = Set.of(
            "authorization",
            "x-api-key",
            "x-gateway-secret",
            "cookie",
            "forwarded",
            "origin",
            "referer"
    );

    private static final Set<String> BLOCKED_RESPONSE_HEADERS = Set.of(
            "set-cookie",
            "server",
            "x-powered-by",
            "location",
            "x-gateway-secret",
            "x-api-key",
            "authorization",
            "www-authenticate",
            "refresh"
    );

    public HttpHeaders filterRequestHeaders(HttpHeaders source) {

        return filter(source, BLOCKED_REQUEST_HEADERS);
    }

    public HttpHeaders filterResponseHeaders(HttpHeaders source) {

        return filter(source, BLOCKED_RESPONSE_HEADERS);
    }

    private HttpHeaders filter(
            HttpHeaders source,
            Set<String> additionalBlocked
    ) {

        HttpHeaders result = new HttpHeaders();

        Set<String> blocked = new HashSet<>(BLOCKED_HEADERS);

        blocked.addAll(additionalBlocked);

        // Remove headers explicitly listed in Connection
        for (String value : source.getOrEmpty("Connection")) {

            for (String name : value.split(",")) {

                blocked.add(
                        name.trim().toLowerCase(Locale.ROOT)
                );
            }
        }

        source.forEach((name, values) -> {

            String lowerName = name.toLowerCase(Locale.ROOT);

            if (!blocked.contains(lowerName)
                    && !lowerName.startsWith("x-forwarded-")
                    && !lowerName.startsWith("access-control-")) {

                result.addAll(name, values);
            }
        });

        return result;
    }
}