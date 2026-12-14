package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import lombok.RequiredArgsConstructor;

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



    public ResponseEntity<byte[]> forward(
            URI providerUri,
            GatewayRequest request
    ) {

        RestClient.RequestBodySpec outgoingRequest =
                gatewayRestClient
                        .method(HttpMethod.valueOf(request.getHttpMethod()))
                        .uri(providerUri)
                        .headers(headers -> {

                            request.getHttpHeaders().forEach((name, values) -> {

                                if (!"secret_api_key".equals((  //just we not share our secret key
                                        name.toLowerCase(Locale.ROOT)
                                ))
                                ) {
                                    headers.addAll(name, values);
                                }
                            });

                        });

        if (request.getBody() != null &&
                request.getBody().length > 0) {

            outgoingRequest.body(request.getBody());
        }

        return outgoingRequest.exchange((sentRequest, response) -> {

            byte[] responseBody =
                    response.getBody().readAllBytes();

            ResponseEntity.BodyBuilder result =
                    ResponseEntity.status(response.getStatusCode());

            if (response.getHeaders().getContentType() != null) { //till now take hearder tell us type of body
                result.contentType(
                        response.getHeaders().getContentType()
                );
            }

            return result.body(responseBody);
        });
    }
}