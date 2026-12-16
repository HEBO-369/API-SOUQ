package com.apisouq.backend.features.gateway.controller;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.service.GatewayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/gateway")
@RequiredArgsConstructor
public class GatewayController {

    private final GatewayService gatewayService;

//    @PreAuthorize("hasRole('USER')")
    @RequestMapping("/{slug}/{*path}")
    public ResponseEntity<byte[]> handleRequest(
            @PathVariable("slug") String slug,
            @PathVariable("path") String path,
            @RequestHeader HttpHeaders headers,
            @RequestBody(required = false) byte[] body,
            HttpServletRequest request
    ) {
//System.out.println("good");
        String prefix = request.getContextPath() //this contextpath if by default it is empty string
                + "/api/gateway/" + slug;

        String rawPath = request.getRequestURI()
                .substring(prefix.length());  // we need the orginal path to make to it forward

        if (rawPath.isEmpty()) {
            rawPath = "/";
        }

        GatewayRequest gatewayRequest = new GatewayRequest(
             slug,path,rawPath, request.getMethod(), request.getQueryString(),headers,body
        );


        return gatewayService.handleRequest(gatewayRequest);
//        return  ResponseEntity.ok(body);
    }
}