package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.analytics.service.RequestLogIngestionService;
import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.dto.GatewayRequestLog;
import com.apisouq.backend.features.gateway.error.GatewayException;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretEncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.nio.channels.UnresolvedAddressException;
import java.net.http.HttpTimeoutException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;


@Slf4j
@Component
@RequiredArgsConstructor
public class RequestForwarder {

    private final RestClient gatewayRestClient;
    private final HeaderPolicy headerPolicy;
    private final Clock clock;
    private final RequestLogIngestionService ingestionService;
    private final GatewaySecretEncryptionService gatewaySecretEncryptionService;

    private static final String GATEWAY_SECRET_HEADER = "X-Gateway-Secret";

    public ResponseEntity<byte[]> forward(
            URI providerUri,
            GatewayRequest request,
            String encryptedGatewaySecret,
            GatewayRequestLog.Builder call
    ) {
        HttpHeaders requestHeaders = headerPolicy.filterRequestHeaders(request.getHttpHeaders());
        requestHeaders.set(GATEWAY_SECRET_HEADER, decryptGatewaySecret(encryptedGatewaySecret));
        RestClient.RequestBodySpec outgoingRequest = gatewayRestClient
                .method(HttpMethod.valueOf(request.getHttpMethod()))
                .uri(providerUri)
                .headers(headers -> headers.addAll(requestHeaders));

        if (request.getBody() != null && request.getBody().length > 0) {
            outgoingRequest.body(request.getBody());
        }

        ResponseEntity<byte[]> upstream = exchange(outgoingRequest, call);
        return new ResponseEntity<>(upstream.getBody(),
                headerPolicy.filterResponseHeaders(upstream.getHeaders()), upstream.getStatusCode());
    }

    private ResponseEntity<byte[]> exchange(RestClient.RequestBodySpec outgoingRequest, GatewayRequestLog.Builder call) {
        call.startedAt(LocalDateTime.now(clock));
        long startNanos = System.nanoTime();
        try {
            return outgoingRequest.exchange((sentRequest, response) -> {
                var statusCode = response.getStatusCode();
                int status = statusCode.value();
                call.statusCode(status).errorType(status >= 400 ? "UPSTREAM_ERROR" : null);
                byte[] body = null;
                if (status >= 200 && status != 204 && status != 205 && status != 304) {
                    body = response.getBody().readAllBytes();
                    call.responseSizeBytes(body.length);
                }
                return new ResponseEntity<>(body, response.getHeaders(), statusCode);
            });
        } catch (RuntimeException ex) {
            String type = classifyFailure(ex);
            boolean timeout = "TIMEOUT".equals(type);
            HttpStatus status = timeout ? HttpStatus.GATEWAY_TIMEOUT : HttpStatus.BAD_GATEWAY;
            call.failure(status.value(), type);
            throw new GatewayException(status,
                    timeout ? "Provider request timed out" : "Provider is unavailable", ex);
        } finally {
            int latencyMs = (int) TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
            submitLog(call.latencyMs(latencyMs).build());
        }
    }

    private void submitLog(GatewayRequestLog call) {
        try {
            ingestionService.recordGatewayCall(call);
        } catch (RuntimeException ex) {
            // Submission can fail on the consumer thread before the async worker starts.
            log.warn("Failed to submit gateway request log for requestId={}: {}",
                    call.requestId(), ex.getClass().getSimpleName());
        }
    }

    private String classifyFailure(Throwable exception) {
        boolean connectionFailure = false;
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException) {
                return "TIMEOUT";
            }
            if (cause instanceof SocketException || cause instanceof UnknownHostException
                    || cause instanceof UnresolvedAddressException) {
                connectionFailure = true;
            }
        }
        return connectionFailure ? "CONNECTION_FAILURE" : "UPSTREAM_FAILURE";
    }

    private String decryptGatewaySecret(String encryptedGatewaySecret) {
        try {
            if (encryptedGatewaySecret == null ||
                    encryptedGatewaySecret.isBlank()) {

                throw new IllegalArgumentException(
                        "Gateway secret is missing"
                );
            }

            return gatewaySecretEncryptionService.decrypt(
                    encryptedGatewaySecret
            );

        } catch (RuntimeException ex) {
            throw new GatewayException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Gateway configuration error",
                    ex
            );
        }
    }
}