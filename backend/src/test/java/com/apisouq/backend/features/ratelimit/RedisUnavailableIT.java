package com.apisouq.backend.features.ratelimit;

import com.apisouq.backend.features.gateway.dto.GatewayRequest;
import com.apisouq.backend.features.gateway.service.RequestForwarder;
import com.apisouq.backend.features.ratelimit.job.QuotaSyncJob;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest(properties = {
        "spring.data.redis.port=1",
        "apisouq.ratelimit.quota-sync-interval=1h"
})
@AutoConfigureMockMvc
@Sql(scripts = {"/sql/ratelimit-test-cleanup.sql", "/sql/ratelimit-test-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/ratelimit-test-cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RedisUnavailableIT {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private QuotaSyncJob quotaSyncJob;

    @MockitoBean
    private RequestForwarder requestForwarder;

    @Test
    void gatewayRequest_redisDown_returns503AndNeverForwards() throws Exception {
        MockHttpServletResponse response = mockMvc
                .perform(get("/api/gateway/rl-test-api/ping").header("X-API-Key", "rl_key_1"))
                .andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(503);
        verify(requestForwarder, never()).forward(any(URI.class), any(GatewayRequest.class), any(), any());
    }

    @Test
    void quotaSync_redisDown_doesNotThrow() {
        assertThatCode(() -> quotaSyncJob.syncOnce()).doesNotThrowAnyException();
    }
}
