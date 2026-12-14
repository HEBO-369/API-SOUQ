package com.apisouq.backend.features.gateway.service;

import org.springframework.stereotype.Component;


import com.apisouq.backend.features.gateway.dto.GatewayRequest;

import org.springframework.stereotype.Component;

import java.net.URI;

@Component
public class ProviderUrlBuilder {

    public URI build(
            String baseUrl,
            GatewayRequest request
    ) {

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException(
                    "Provider base URL is missing"
            );
        }

        String normalizedBaseUrl =
                baseUrl.replaceAll("/+$", "");

        String path = request.getRawPath();

        if (!path.startsWith("/")) {
            path = "/" + path;
        }

        String targetUrl = normalizedBaseUrl + path;

        if (request.getQueryString() != null) {
            targetUrl += "?" + request.getQueryString();
        }

        return URI.create(targetUrl);
    }
}