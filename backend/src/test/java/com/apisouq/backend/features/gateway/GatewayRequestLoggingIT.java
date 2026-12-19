package com.apisouq.backend.features.gateway;

import com.apisouq.backend.features.apikey.service.ApiKeyCacheService;
import com.apisouq.backend.features.gateway.security.secret.GatewaySecretEncryptionService;
import com.apisouq.backend.features.ratelimit.service.QuotaService;
import com.apisouq.backend.features.ratelimit.service.RateLimiter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.http.client.MockClientHttpResponse;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import java.net.ConnectException;
import java.net.http.HttpTimeoutException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest
@AutoConfigureMockMvc
@Sql({"/sql/ratelimit-test-cleanup.sql", "/sql/ratelimit-test-data.sql"})
@Sql(scripts = "/sql/ratelimit-test-cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class GatewayRequestLoggingIT {
    private static final String PATH = "/api/gateway/rl-test-api/ping";
    private static final String PROVIDER = "http://localhost:9/ping";
    private static MockRestServiceServer server;

    @TestBean private RestClient gatewayRestClient;
    @Autowired private MockMvc mvc;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private GatewaySecretEncryptionService secrets;
    @MockitoBean private ApiKeyCacheService cache;
    @MockitoBean private RateLimiter rateLimiter;
    @MockitoBean private QuotaService quota;

    static RestClient gatewayRestClient() {
        RestClient.Builder client = RestClient.builder();
        server = MockRestServiceServer.bindTo(client).build();
        return client.build();
    }

    @BeforeEach
    void prepareProvider() {
        server.reset();
        jdbc.update("UPDATE api_projects SET gateway_secret = ? WHERE id = 9301", secrets.encrypt("test-secret"));
        when(quota.hasRemaining(any())).thenReturn(true);
        when(rateLimiter.isAllowed(any())).thenReturn(true);
    }

    @Test
    void recordsOneRowPerExchangeWithVerifiedIdentifiersAndNoPayloads() throws Exception {
        server.expect(requestTo(PROVIDER + "?token=query-secret")).andRespond(request -> {
            assertThat(request.getHeaders().getFirst("X-API-Key")).isNull();
            assertThat(request.getHeaders().getFirst("Authorization")).isNull();
            assertThat(request.getHeaders().getFirst("X-Gateway-Secret")).isEqualTo("test-secret");
            return new MockClientHttpResponse("body-secret".getBytes(), HttpStatus.OK);
        });
        server.expect(requestTo(PROVIDER)).andRespond(request ->
                new MockClientHttpResponse(new byte[3], HttpStatus.BAD_REQUEST));
        server.expect(requestTo(PROVIDER)).andRespond(request ->
                new MockClientHttpResponse(new byte[4], HttpStatus.SERVICE_UNAVAILABLE));
        server.expect(requestTo(PROVIDER)).andRespond(request -> {
            throw new HttpTimeoutException("timeout-secret");
        });
        server.expect(requestTo(PROVIDER)).andRespond(request -> {
            throw new ConnectException("connection-secret");
        });

        mvc.perform(get(PATH + "?token=query-secret").servletPath(PATH).header("X-API-Key", "rl_key_4")
                        .header("Authorization", "Bearer auth-secret"))
                .andExpect(result -> assertThat(result.getResponse().getContentAsString()).isEqualTo("body-secret"));
        assertThat(call("rl_key_4")).isEqualTo(400);
        assertThat(call("rl_key_4")).isEqualTo(503);
        assertThat(call("rl_key_4")).isEqualTo(504);
        assertThat(call("rl_key_4")).isEqualTo(502);
        server.verify();
        verify(quota).recordSuccess(any());

        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(jdbc.queryForObject(
                "SELECT COALESCE(SUM(total_requests), 0) FROM api_analytics WHERE api_id = 9301", Long.class))
                .isEqualTo(5));
        var rows = jdbc.queryForList("SELECT * FROM api_request_logs WHERE api_id = 9301 ORDER BY status_code");
        assertThat(rows).hasSize(5).allSatisfy(row -> {
            assertThat(row).containsEntry("buyer_id", 9305).containsEntry("subscription_id", 9304)
                    .containsEntry("api_key_id", 9304).containsEntry("endpoint_id", 9301)
                    .containsEntry("http_method", "GET");
            assertThat(row.get("created_at")).isNotNull();
            assertThat((Integer) row.get("latency_ms")).isNotNegative();
            assertThat(row.toString()).doesNotContain("rl_key_4", "secret", "Bearer", "X-API-Key");
        });
        assertThat(rows).extracting(row -> UUID.fromString((String) row.get("request_id"))).doesNotHaveDuplicates();
        assertThat(rows).extracting(row -> row.get("status_code")).containsExactly(200, 400, 502, 503, 504);
        assertThat(rows).extracting(row -> row.get("response_size_bytes")).containsExactly(11, 3, 0, 4, 0);
        assertThat(rows).extracting(row -> row.get("error_type"))
                .containsExactly(null, "UPSTREAM_ERROR", "CONNECTION_FAILURE", "UPSTREAM_ERROR", "TIMEOUT");
    }

    @Test
    void preForwardRejectionsNeverReachProviderOrLogTable() throws Exception {
        assertThat(call("invalid")).isEqualTo(401);
        jdbc.update("UPDATE subscriptions SET status = 'EXPIRED' WHERE id = 9302");
        assertThat(call("rl_key_2")).isEqualTo(403);
        when(quota.hasRemaining(any())).thenReturn(false);
        assertThat(call("rl_key_4")).isEqualTo(429);
        when(quota.hasRemaining(any())).thenReturn(true);
        when(rateLimiter.isAllowed(any())).thenReturn(false);
        assertThat(call("rl_key_4")).isEqualTo(429);
        when(rateLimiter.isAllowed(any())).thenReturn(true);
        jdbc.update("UPDATE api_projects SET gateway_secret = 'invalid' WHERE id = 9301");
        assertThat(call("rl_key_4")).isEqualTo(500);

        server.verify();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM api_request_logs WHERE api_id = 9301", Integer.class))
                .isZero();
    }

    private int call(String key) throws Exception {
        return mvc.perform(get(PATH).header("X-API-Key", key)).andReturn().getResponse().getStatus();
    }
}
