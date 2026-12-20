package com.apisouq.backend.features.gateway.service;

import com.apisouq.backend.features.analytics.service.RequestLogIngestionService;
import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.dto.GatewayRequestLog;
import com.apisouq.backend.features.gateway.error.GatewayException;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretEncryptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.io.InputStream;
import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;

class RequestForwarderTest {
    private final URI uri = URI.create("https://provider.test/ping");
    private final RestClient.Builder client = RestClient.builder();
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(client).build();
    private final GatewaySecretEncryptionService secrets = mock(GatewaySecretEncryptionService.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-02T03:04:05Z"), ZoneOffset.UTC);
    private final RequestLogIngestionService ingestion = mock(RequestLogIngestionService.class);
    private final RequestForwarder forwarder = new RequestForwarder(
            client.build(), new HeaderPolicy(), clock, ingestion, secrets);
    private final GatewayRequest request = new GatewayRequest(
            "project", "/ping", "/ping", "GET", null, new HttpHeaders(), null);
    private final GatewayRequestLog.Builder call = GatewayRequestLog.builder();

    @BeforeEach
    void configureSecret() {
        when(secrets.decrypt("encrypted")).thenReturn("secret");
    }

    @Test
    void capturesExchangeStartDurationAndBinaryResponseSize() {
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
        verify(ingestion).recordGatewayCall(call.build());
        server.verify();
    }

    @ParameterizedTest
    @CsvSource({"204,0,", "304,0,", "400,2,UPSTREAM_ERROR", "504,2,UPSTREAM_ERROR"})
    void recordsProviderStatusIncludingHttpErrors(int status, int size, String errorType) {
        server.expect(requestTo(uri)).andRespond(outgoing ->
                new MockClientHttpResponse(new byte[2], HttpStatus.valueOf(status)));

        var response = forwarder.forward(uri, request, "encrypted", call);

        assertThat(response.getStatusCode().value()).isEqualTo(status);
        assertThat(call.build().statusCode()).isEqualTo(status);
        assertThat(call.build().errorType()).isEqualTo(errorType);
        verify(ingestion).recordGatewayCall(call.build());
        assertThat(call.build().responseSizeBytes()).isEqualTo(size);
    }

    @ParameterizedTest
    @CsvSource({"timeout,504,TIMEOUT", "socketTimeout,504,TIMEOUT", "connect,502,CONNECTION_FAILURE",
            "dns,502,CONNECTION_FAILURE", "other,502,UPSTREAM_FAILURE"})
    void classifiesTransportFailures(String failure, int status, String errorType) {
        server.expect(requestTo(uri)).andRespond(outgoing -> {
            throw switch (failure) {
                case "timeout" -> new IOException(new HttpTimeoutException("timeout"));
                case "socketTimeout" -> new SocketTimeoutException();
                case "connect" -> new ConnectException();
                case "dns" -> new UnknownHostException();
                default -> new IOException("transport failure");
            };
        });

        assertThatThrownBy(() -> forwarder.forward(uri, request, "encrypted", call))
                .isInstanceOfSatisfying(GatewayException.class,
                        ex -> assertThat(ex.getStatus().value()).isEqualTo(status));
        assertThat(call.build().statusCode()).isEqualTo(status);
        assertThat(call.build().errorType()).isEqualTo(errorType);
        verify(ingestion).recordGatewayCall(call.build());
        assertThat(call.build().responseSizeBytes()).isZero();
    }

    @Test
    void keepsReceivedStatusIfBodyReadFails() {
        InputStream body = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new SocketTimeoutException();
            }
        };
        server.expect(requestTo(uri)).andRespond(outgoing -> new MockClientHttpResponse(body, HttpStatus.OK));

        assertThatThrownBy(() -> forwarder.forward(uri, request, "encrypted", call))
                .isInstanceOfSatisfying(GatewayException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.GATEWAY_TIMEOUT));
        assertThat(call.build().statusCode()).isEqualTo(200);
        assertThat(call.build().errorType()).isEqualTo("TIMEOUT");
    }

    @Test
    void secretFailureDoesNotStartAnExchange() {
        when(secrets.decrypt("encrypted")).thenThrow(new IllegalArgumentException());
        assertThatThrownBy(() -> forwarder.forward(uri, request, "encrypted", call))
                .isInstanceOfSatisfying(GatewayException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR));
        assertThat(call.build().startedAt()).isNull();
        verifyNoInteractions(ingestion);
        server.verify();
    }

    @Test
    void rejectedSubmissionPreservesProviderResponse() {
        doThrow(new TaskRejectedException("busy")).when(ingestion).recordGatewayCall(any());
        server.expect(requestTo(uri)).andRespond(outgoing ->
                new MockClientHttpResponse(new byte[]{7}, HttpStatus.CREATED));

        var response = forwarder.forward(uri, request, "encrypted", call);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).containsExactly(7);
        verify(ingestion).recordGatewayCall(any());
    }

    @Test
    void rejectedSubmissionPreservesOriginalGatewayFailure() {
        doThrow(new TaskRejectedException("busy")).when(ingestion).recordGatewayCall(any());
        server.expect(requestTo(uri)).andRespond(outgoing -> {
            throw new SocketTimeoutException();
        });

        assertThatThrownBy(() -> forwarder.forward(uri, request, "encrypted", call))
                .isInstanceOfSatisfying(GatewayException.class,
                        ex -> assertThat(ex.getStatus()).isEqualTo(HttpStatus.GATEWAY_TIMEOUT));
        verify(ingestion).recordGatewayCall(any());
    }
}
