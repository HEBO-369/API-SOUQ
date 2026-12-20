package com.apisouq.backend.features.analytics;

import com.apisouq.backend.features.analytics.service.RequestLogIngestionService;
import com.apisouq.backend.features.gateway.dto.GatewayRequestLog;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@ExtendWith(OutputCaptureExtension.class)
@Sql({"/sql/ratelimit-test-cleanup.sql", "/sql/ratelimit-test-data.sql"})
@Sql(scripts = "/sql/ratelimit-test-cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RequestLogAsyncIT {
    @Autowired private RequestLogIngestionService service;
    @Autowired private TransactionTemplate transaction;
    @Autowired private JdbcTemplate jdbc;

    @Test
    void callerReturnsWhileInsertIsBlockedAndMetricsCannotRollBackTheLog(CapturedOutput output) {
        // This value fits the log's INTEGER but exceeds the aggregate's DECIMAL(10,2).
        var call = new GatewayRequestLog("async-test", 9305, 9304, 9304, 9301, 9301,
                "GET", 200, Integer.MAX_VALUE, 0, null, null, LocalDateTime.of(2026, 1, 2, 3, 4));

        transaction.executeWithoutResult(status -> {
            // The insert must wait for its subscription foreign key check.
            jdbc.queryForObject("SELECT id FROM subscriptions WHERE id = 9304 FOR UPDATE", Integer.class);
            CompletableFuture.runAsync(() -> service.recordGatewayCall(call))
                    .orTimeout(3, TimeUnit.SECONDS).join();
            assertThat(countLogs()).isZero();
        });

        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(output.getAll())
                .contains("Failed to update gateway analytics for requestId=async-test"));
        assertThat(countLogs()).isOne();
        assertThat(jdbc.queryForObject("SELECT count(*) FROM api_analytics WHERE api_id = 9301", Integer.class))
                .isZero();
    }

    private int countLogs() {
        return jdbc.queryForObject(
                "SELECT count(*) FROM api_request_logs WHERE request_id = 'async-test'", Integer.class);
    }
}
