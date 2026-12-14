package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import org.springframework.stereotype.Service;


import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import java.net.URI;

@Service
@RequiredArgsConstructor
public class GatewayService {

    private final EndpointResolver endpointResolver;

    private final ProviderUrlBuilder providerUrlBuilder;

    private final RequestForwarder requestForwarder;


    public ResponseEntity<byte[]> handleRequest(
            GatewayRequest request
    ) {

        // 1. Resolve project
        ApiProjectEntity project =
                endpointResolver.resolveProject(
                        request.getSlug()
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

        // 4. Forward request
        return requestForwarder.forward(
                providerUri,
                request
        );
    }
}