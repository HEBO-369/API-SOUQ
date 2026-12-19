package com.apisouq.backend.features.analytics.repository;

import com.apisouq.backend.features.analytics.entity.ApiAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface VendorAnalyticsRepository extends JpaRepository<ApiAnalytics, Integer> {

    Optional<ApiAnalytics> findByApiId(Integer apiId);

    @Query(value = "SELECT EXISTS(SELECT 1 FROM api_projects WHERE id = :apiId AND seller_id = :sellerId)", nativeQuery = true)
    boolean isOwner(@Param("apiId") Integer apiId, @Param("sellerId") Integer sellerId);

    @Transactional
    @Modifying
    @Query(value = """
        INSERT INTO api_analytics (
            api_id, total_requests, successful_requests, failed_requests,
            average_latency_ms, total_response_size_bytes, last_updated_at
        )
        VALUES (
            :apiId, 1,
            CASE WHEN :isSuccess THEN 1 ELSE 0 END,
            CASE WHEN :isSuccess THEN 0 ELSE 1 END,
            :latencyMs, :responseSizeBytes, CURRENT_TIMESTAMP
        )
        ON CONFLICT (api_id) DO UPDATE SET
            average_latency_ms = ROUND(
                ((api_analytics.average_latency_ms * api_analytics.total_requests) + :latencyMs)
                / (api_analytics.total_requests + 1),
                2
            ),
            total_requests = api_analytics.total_requests + 1,
            successful_requests = api_analytics.successful_requests + CASE WHEN :isSuccess THEN 1 ELSE 0 END,
            failed_requests = api_analytics.failed_requests + CASE WHEN :isSuccess THEN 0 ELSE 1 END,
            total_response_size_bytes = api_analytics.total_response_size_bytes + :responseSizeBytes,
            last_updated_at = CURRENT_TIMESTAMP
        """, nativeQuery = true)
    void upsertRequestMetrics(
            @Param("apiId") Integer apiId,
            @Param("isSuccess") boolean isSuccess,
            @Param("latencyMs") int latencyMs,
            @Param("responseSizeBytes") long responseSizeBytes
    );
}