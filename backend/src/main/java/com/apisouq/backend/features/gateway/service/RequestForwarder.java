package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.error.GatewayException;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretEncryptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import org.springframework.http.HttpStatus;

import java.net.URI;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;


@Component
@RequiredArgsConstructor
public class RequestForwarder {

    private final RestClient gatewayRestClient;
    private final HeaderPolicy headerPolicy;

    private final GatewaySecretEncryptionService gatewaySecretEncryptionService;

    private static final String GATEWAY_SECRET_HEADER = "X-Gateway-Secret";

    public ResponseEntity<byte[]> forward(
            URI providerUri,
            GatewayRequest request,
            String encryptedGatewaySecret
    ) {
        try {
            HttpHeaders requestHeaders =
                    headerPolicy.filterRequestHeaders(
                            request.getHttpHeaders()
                    );


    String gatewaySecret = decryptGatewaySecret(encryptedGatewaySecret);

            requestHeaders.set(GATEWAY_SECRET_HEADER, gatewaySecret);
            RestClient.RequestBodySpec outgoingRequest =
                    gatewayRestClient
                            .method(HttpMethod.valueOf(request.getHttpMethod()))
                            .uri(providerUri)
                            .headers(headers ->
                                    headers.addAll(requestHeaders)
                            );

            if (request.getBody() != null &&
                    request.getBody().length > 0) {

                outgoingRequest.body(request.getBody());
            }

            return outgoingRequest.exchange((sentRequest, response) -> {

                HttpHeaders responseHeaders =
                        headerPolicy.filterResponseHeaders(
                                response.getHeaders()
                        );
                int status = response.getStatusCode().value();
                byte[] responseBody = null;

                if (status >= 200 && status != 204 && status != 205
                        && status != 304) {

                    responseBody = response.getBody().readAllBytes();
                }

                return ResponseEntity
                        .status(response.getStatusCode())
                        .headers(responseHeaders)
                        .body(responseBody);
            });

        } catch (
                RestClientException ex) {

            if (isTimeout(ex)) {

                throw new GatewayException(
                        HttpStatus.GATEWAY_TIMEOUT,
                        "Provider request timed out",
                        ex
                );
            }

            throw new GatewayException(
                    HttpStatus.BAD_GATEWAY,
                    "Provider is unavailable",
                    ex
            );
        }
    }
    private boolean isTimeout(Throwable exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof HttpTimeoutException ||
                    cause instanceof SocketTimeoutException) {

                return true;
            }

            cause = cause.getCause();
        }

        return false;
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