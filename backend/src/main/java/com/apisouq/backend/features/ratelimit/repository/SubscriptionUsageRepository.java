package com.apisouq.backend.features.ratelimit.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SubscriptionUsageRepository {

    private final JdbcTemplate jdbcTemplate;

    public Optional<Integer> findRequestsUsed(Integer subscriptionId) {
        List<Integer> rows = jdbcTemplate.query(
                "SELECT COALESCE(requests_used, 0) FROM subscriptions WHERE id = ?",
                (rs, i) -> rs.getInt(1),
                subscriptionId
        );
        return rows.stream().findFirst();
    }

    public int syncRequestsUsed(Integer subscriptionId, long used) {
        return jdbcTemplate.update(
                """
                UPDATE subscriptions
                SET requests_used = GREATEST(COALESCE(requests_used, 0), ?), updated_at = CURRENT_TIMESTAMP
                WHERE id = ? AND status = 'ACTIVE'
                """,
                (int) Math.min(used, Integer.MAX_VALUE),
                subscriptionId
        );
    }
}
