package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.dto.GatewayRequestLog;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretEncryptionService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;

class RequestForwarderTest {
    private final URI uri = URI.create("https://provider.test/ping");
    private final RestClient.Builder client = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(client).build();
    private final GatewaySecretEncryptionService secrets = mock(GatewaySecretEncryptionService.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);
    private final RequestForwarder forwarder = new RequestForwarder(client.build(), new HeaderPolicy(), clock, secrets);
    private final GatewayRequest request = new GatewayRequest(
            "project", "/ping", "/ping", "GET", null, new HttpHeaders(), null);
    private final GatewayRequestLog.Builder call = GatewayRequestLog.builder();

    @Test
    void capturesExchangeStartDurationAndBinaryResponseSize() {
        when(secrets.decrypt("encrypted")).thenReturn("secret");
        byte[] bytes = {0, -1, 42};
        server.expect(requestTo(uri)).andRespond(outgoing -> {
            java.util.concurrent.locks.LockSupport.parkNanos(20_000_000);
            return new MockClientHttpResponse(bytes, HttpStatus.OK);
        });

        var response = forwarder.forward(uri, request, "encrypted", call);

        assertThat(response.getBody()).isEqualTo(bytes);
        GatewayRequestLog log = call.build();
        assertThat(log.startedAt()).isEqualTo(LocalDateTime.now(clock));
        assertThat(log.latencyMs()).isGreaterThanOrEqualTo(10);
        assertThat(log.statusCode()).isEqualTo(200);
        assertThat(log.responseSizeBytes()).isEqualTo(3);
        assertThat(log.errorType()).isNull();
        server.verify();
    }
}
