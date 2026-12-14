package com.apisouq.backend.features.gateway.dto;

import com.apisouq.backend.features.seller.entity.HttpMethod;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpHeaders;

@AllArgsConstructor
@Getter
public class GatewayRequest {
    String slug;
    String path;
    String rawPath;
    String httpMethod;
    String queryString;
    HttpHeaders httpHeaders;
    byte[]body;

}
