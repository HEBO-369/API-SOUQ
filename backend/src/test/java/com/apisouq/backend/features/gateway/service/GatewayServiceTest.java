package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.apikey.dto.ApiKeyContext;
import com.apisouq.backend.features.apikey.entity.ApiKeyStatus;
import com.apisouq.backend.features.buyer.entity.SubscriptionStatus;
import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.dto.GatewayRequestLog;
import com.apisouq.backend.features.gateway.security.ApiKeyAuthenticationService;
import com.apisouq.backend.features.gateway.security.ApiKeyExtractor;
import com.apisouq.backend.features.gateway.security.SubscriptionAuthorizationService;
import com.apisouq.backend.features.ratelimit.service.RequestLimitGuard;
import com.apisouq.backend.features.seller.entity.ApiEndpointEntity;
import com.apisouq.backend.features.seller.entity.ApiProjectEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GatewayServiceTest {
    private final EndpointResolver resolver = mock(EndpointResolver.class);
    private final ApiKeyAuthenticationService auth = mock(ApiKeyAuthenticationService.class);
    private final RequestForwarder forwarder = mock(RequestForwarder.class);
    private final RequestLimitGuard limits = mock(RequestLimitGuard.class);
    private final GatewayService gateway = new GatewayService(resolver, new ProviderUrlBuilder(), forwarder,
            new ApiKeyExtractor(), auth, new SubscriptionAuthorizationService(), limits);
    private final GatewayRequest request = new GatewayRequest(
            "project", "/items", "/items", "PUT", null, new HttpHeaders(), null);

    @BeforeEach
    void authorize() {
        request.getHttpHeaders().set("X-API-Key", "test-key");
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        when(auth.authenticate("test-key")).thenReturn(new ApiKeyContext(11, ApiKeyStatus.ACTIVE,
                22, SubscriptionStatus.ACTIVE, 33, 44, 55, now.minusDays(1), now.plusDays(1), 0, 100, 10));
        when(resolver.resolveProject("project")).thenReturn(ApiProjectEntity.builder()
                .id(44).externalBaseUrl("https://provider.test").gatewaySecret("encrypted").build());
    }

    @Test
    void associatesDistinctResolvedIdsWithTheRequestedMethod() {
        ApiEndpointEntity endpoint = new ApiEndpointEntity();
        endpoint.setId(66);
        when(resolver.resolveEndpoint(44, "PUT", "/items")).thenReturn(endpoint);
        when(forwarder.forward(any(), any(), any(), any())).thenReturn(ResponseEntity.noContent().build());

        gateway.handleRequest(request);

        var captured = ArgumentCaptor.forClass(GatewayRequestLog.Builder.class);
        verify(forwarder).forward(any(), eq(request), eq("encrypted"), captured.capture());
        GatewayRequestLog log = captured.getValue().build();
        assertThat(log.apiKeyId()).isEqualTo(11);
        assertThat(log.subscriptionId()).isEqualTo(22);
        assertThat(log.buyerId()).isEqualTo(33);
        assertThat(log.apiId()).isEqualTo(44);
        assertThat(log.endpointId()).isEqualTo(66);
        assertThat(log.httpMethod()).isEqualTo("PUT");
    }

    @Test
    void unresolvedEndpointStopsBeforeForwarding() {
        when(resolver.resolveEndpoint(44, "PUT", "/items"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));
        assertThatThrownBy(() -> gateway.handleRequest(request)).isInstanceOf(ResponseStatusException.class);
        verifyNoInteractions(forwarder, limits);
    }
}
