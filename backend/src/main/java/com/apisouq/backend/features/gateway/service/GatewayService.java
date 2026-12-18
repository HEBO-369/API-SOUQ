package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.analytics.service.RequestLogIngestionService;
import com.apisouq.backend.features.apikey.dto.ApiKeyContext;
import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.error.GatewayException;
import com.apisouq.backend.features.gateway.security.ApiKeyAuthenticationService;
import com.apisouq.backend.features.gateway.security.ApiKeyExtractor;
import com.apisouq.backend.features.gateway.security.SubscriptionAuthorizationService;
import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.service.RequestLimitGuard;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GatewayService {

    private final EndpointResolver endpointResolver;

    private final ProviderUrlBuilder providerUrlBuilder;

    private final RequestForwarder requestForwarder;

    private final ApiKeyExtractor apiKeyExtractor;
    private final ApiKeyAuthenticationService apiKeyAuthenticationService;
    private final SubscriptionAuthorizationService subscriptionAuthorizationService;
    private final RequestLimitGuard requestLimitGuard;
    private final RequestLogIngestionService requestLogIngestionService;

    public ResponseEntity<byte[]> handleRequest(
            GatewayRequest request
    ) {

        String rawApiKey = apiKeyExtractor.extract(
                request.getHttpHeaders()
        );
        ApiKeyContext context =
                apiKeyAuthenticationService.authenticate(rawApiKey);

        // 1. Resolve project
        ApiProjectEntity project =
                endpointResolver.resolveProject(
                        request.getSlug()
                );
        subscriptionAuthorizationService.authorize(
                context,
                project.getId()
        );

        // 2. Resolve endpoint
        ApiEndpointEntity endpoint =
                endpointResolver.resolveEndpoint(
                        project.getId(),
                        request.getHttpMethod(),
                        request.getRawPath()
                );

        // 3. Construct provider URL
        URI providerUri = providerUrlBuilder.build(
                project.getExternalBaseUrl(),
                request
        );

        // 4. Rate limit + quota (quota read first, then rate-limit increment)
        RateLimitContext limitContext = new RateLimitContext(
                context.subscriptionId(),
                context.requestLimit(),
                context.rateLimitPerMinute(),
                context.endDate()
        );
        requestLimitGuard.checkBeforeForward(limitContext);

        // 5. Forward request
        String requestId = UUID.randomUUID().toString();
        long startNanos = System.nanoTime();
        ResponseEntity<byte[]> response;
        try {
            response = requestForwarder.forward(
                    providerUri,
                    request,
                    project.getGatewaySecret()
            );
        } catch (GatewayException ex) {
            int latencyMs = (int) ((System.nanoTime() - startNanos) / 1_000_000L);
            int statusCode = ex.getStatus().value();
            String errorType = ex.getStatus() == HttpStatus.GATEWAY_TIMEOUT
                    ? "TIMEOUT"
                    : "CONNECTION_FAILURE";

            requestLogIngestionService.recordGatewayCall(
                    requestId,
                    context.buyerId(),
                    context.subscriptionId(),
                    context.apiKeyId(),
                    project.getId(),
                    endpoint.getId(),
                    request.getHttpMethod(),
                    statusCode,
                    latencyMs,
                    0,
                    errorType,
                    null
            );
            throw ex;
        }

        int latencyMs = (int) ((System.nanoTime() - startNanos) / 1_000_000L);
        int statusCode = response.getStatusCode().value();
        int responseSizeBytes = response.getBody() != null ? response.getBody().length : 0;
        String errorType = statusCode >= 400 ? "UPSTREAM_ERROR" : null;

        requestLogIngestionService.recordGatewayCall(
                requestId,
                context.buyerId(),
                context.subscriptionId(),
                context.apiKeyId(),
                project.getId(),
                endpoint.getId(),
                request.getHttpMethod(),
                statusCode,
                latencyMs,
                responseSizeBytes,
                errorType,
                null
        );

        // 6. Count the request against the quota only if the provider answered 2xx
        requestLimitGuard.recordAfterResponse(limitContext, statusCode);
        return response;
    }
}