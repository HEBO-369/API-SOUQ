package com.apisouq.backend.features.ratelimit;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.service.RequestForwarder;
import com.apisouq.backend.features.ratelimit.support.AbstractRedisIT;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static com.apisouq.backend.features.ratelimit.support.ConcurrencyTestSupport.runAtSameTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


//rl_key_1 = rate 3/min | rl_key_2 = quota 2 | rl_key_3 = unlimited
// rl_key_4 = 7 of 10 used in the DB | rl_key_5 = rate 50/min

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = {"/sql/ratelimit-test-cleanup.sql", "/sql/ratelimit-test-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/ratelimit-test-cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
@TestPropertySource(properties = {
        "spring.datasource.hikari.maximum-pool-size=40",
        "spring.datasource.hikari.connection-timeout=60000",
        "spring.jpa.open-in-view=false"
})
class GatewayRateLimitIT extends AbstractRedisIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RequestForwarder requestForwarder;

    @BeforeEach
    void providerAnswers200() {
        providerAnswers(200);
    }

    private void providerAnswers(int status) {
        when(requestForwarder.forward(any(URI.class), any(GatewayRequest.class), any(), any()))
                .thenReturn(ResponseEntity.status(status).body(new byte[0]));
    }

    private MockHttpServletResponse call(String apiKey) throws Exception {
        return mockMvc.perform(get("/api/gateway/rl-test-api/ping").header("X-API-Key", apiKey))
                .andReturn().getResponse();
    }

    private String quotaCounter(int subscriptionId) {
        return redisTemplate.opsForValue().get(RateLimitKeys.quotaKey(subscriptionId));
    }

    @Test
    void rateLimit_exceeded_returns429WithRetryAfter() throws Exception {
        for (int i = 0; i < 3; i++) {
            assertThat(call("rl_key_1").getStatus()).isEqualTo(200);
        }

        MockHttpServletResponse blocked = call("rl_key_1");

        assertThat(blocked.getStatus()).isEqualTo(429);
        assertThat(Long.parseLong(blocked.getHeader(HttpHeaders.RETRY_AFTER))).isBetween(1L, 60L);
    }

    @Test
    void rateLimit_countsAllForwardedRequests_evenFailedOnes() throws Exception {
        providerAnswers(500);
        for (int i = 0; i < 3; i++) {
            assertThat(call("rl_key_1").getStatus()).isEqualTo(500);
        }

        assertThat(call("rl_key_1").getStatus()).isEqualTo(429);
    }

    @Test
    void quota_exhausted_returns429WithoutRetryAfter() throws Exception {
        assertThat(call("rl_key_2").getStatus()).isEqualTo(200);
        assertThat(call("rl_key_2").getStatus()).isEqualTo(200);

        MockHttpServletResponse blocked = call("rl_key_2");

        assertThat(blocked.getStatus()).isEqualTo(429);
        assertThat(blocked.getHeader(HttpHeaders.RETRY_AFTER)).isNull();
    }

    @Test
    void quota_countsOnly2xxResponses() throws Exception {
        providerAnswers(500);
        for (int i = 0; i < 5; i++) {
            assertThat(call("rl_key_2").getStatus()).isEqualTo(500);
        }
        assertThat(quotaCounter(9302)).isIn((String) null, "0");

        providerAnswers(200);
        assertThat(call("rl_key_2").getStatus()).isEqualTo(200);
        assertThat(call("rl_key_2").getStatus()).isEqualTo(200);
        assertThat(call("rl_key_2").getStatus()).isEqualTo(429);
    }

    @Test
    void quotaRejectedRequests_doNotBurnRateLimitTokens() throws Exception {
        redisTemplate.opsForValue().set(RateLimitKeys.quotaKey(9302), "2"); // quota already used up

        for (int i = 0; i < 3; i++) {
            assertThat(call("rl_key_2").getStatus()).isEqualTo(429);
        }

        assertThat(redisTemplate.keys(RateLimitKeys.RATE_LIMIT_PREFIX + "9302:*")).isEmpty();
    }

    @Test
    void unlimitedPlan_neverLimited_andUsesNoRedisCounters() throws Exception {
        for (int i = 0; i < 30; i++) {
            assertThat(call("rl_key_3").getStatus()).isEqualTo(200);
        }

        assertThat(quotaCounter(9303)).isNull();
        assertThat(redisTemplate.keys(RateLimitKeys.RATE_LIMIT_PREFIX + "9303:*")).isEmpty();
    }

    @Test
    void afterRedisRestart_quotaIsRestoredFromDatabase_notResetToZero() throws Exception {
        // Redis is empty here (flushed before each test) but the DB says 7 of 10 are used
        assertThat(call("rl_key_4").getStatus()).isEqualTo(200); // 8
        assertThat(call("rl_key_4").getStatus()).isEqualTo(200); // 9
        assertThat(call("rl_key_4").getStatus()).isEqualTo(200); // 10
        assertThat(call("rl_key_4").getStatus()).isEqualTo(429);
        assertThat(quotaCounter(9304)).isEqualTo("10");
    }

    @Test
    void concurrentRequests_100ThreadsLimit50_exactly50Allowed() throws Exception {
        List<Integer> statuses = new ArrayList<>(runAtSameTime(100, () -> call("rl_key_5").getStatus()));
        assertThat(statuses.stream().filter(s -> s == 200)).hasSize(50);
        assertThat(statuses.stream().filter(s -> s == 429)).hasSize(50);
    }
}
