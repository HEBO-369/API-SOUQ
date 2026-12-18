package com.apisouq.backend.features.analytics;

import com.apisouq.backend.features.analytics.service.RequestLogIngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Sql(scripts = {"/sql/ratelimit-test-cleanup.sql", "/sql/ratelimit-test-data.sql"},
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/sql/ratelimit-test-cleanup.sql",
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RequestLogIngestionServiceIT {

    @Autowired
    private RequestLogIngestionService ingestionService;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void recordGatewayCall_writesLogButNeverTouchesRequestsUsed() throws InterruptedException {
        // subscription 9304 has requests_used = 7 , the sync job is the only writer of that column
        ingestionService.recordGatewayCall("req-test-1", 9305, 9304, 9304, 9301, 9301, "GET", 200, 12, 100, null, "EG");
        ingestionService.recordGatewayCall("req-test-2", 9305, 9304, 9304, 9301, 9301, "GET", 500, 12, 100, "UPSTREAM", "EG");

        // Wait briefly for @Async persistence to complete
        Integer logs = 0;
        for (int i = 0; i < 20; i++) {
            logs = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM api_request_logs WHERE subscription_id = 9304", Integer.class);
            if (logs != null && logs == 2) {
                break;
            }
            Thread.sleep(100);
        }

        Integer used = jdbcTemplate.queryForObject(
                "SELECT requests_used FROM subscriptions WHERE id = 9304", Integer.class);

        assertThat(logs).isEqualTo(2);
        assertThat(used).isEqualTo(7);
    }
}