package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.util.Locale;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class RequestForwarder {

    private final RestClient gatewayRestClient;
    private final HeaderPolicy headerPolicy;


    public ResponseEntity<byte[]> forward(
            URI providerUri,
            GatewayRequest request
    ) {

        HttpHeaders requestHeaders =
                headerPolicy.filterRequestHeaders(
                        request.getHttpHeaders()
                );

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

    }
}