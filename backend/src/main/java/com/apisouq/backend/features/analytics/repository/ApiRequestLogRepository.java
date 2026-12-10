package com.apisouq.backend.features.analytics.repository;

import com.apisouq.backend.features.analytics.entity.ApiRequestLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApiRequestLogRepository extends JpaRepository<ApiRequestLog, Long> {

    // 1. Headline KPIs + Unique Breakdown Counts in one pass
    @Query(value = """
        SELECT
            COUNT(*) AS total_calls,
            COALESCE(ROUND(100.0 * COUNT(*) FILTER (WHERE l.status_code >= 400) / NULLIF(COUNT(*), 0), 2), 0) AS error_rate_pct,
            COALESCE(ROUND(AVG(l.latency_ms), 2), 0) AS avg_latency_ms,
            COUNT(DISTINCT l.endpoint_id) AS unique_endpoints,
            COUNT(DISTINCT l.buyer_id) AS unique_consumers,
            COUNT(DISTINCT p.version) AS unique_versions,
            COUNT(DISTINCT e.http_method) AS unique_methods,
            COUNT(DISTINCT l.status_code) AS unique_responses,
            COUNT(DISTINCT l.country_code) FILTER (WHERE l.country_code IS NOT NULL) AS unique_locations
        FROM api_request_logs l
        JOIN api_endpoints e ON e.id = l.endpoint_id
        JOIN api_projects p ON p.id = l.api_id
        WHERE l.api_id = :apiId
          AND l.created_at >= :startTime
          AND l.created_at <= :endTime
          AND (CAST(:endpointId AS INTEGER) IS NULL OR l.endpoint_id = CAST(:endpointId AS INTEGER))
          AND (CAST(:buyerId AS INTEGER) IS NULL OR l.buyer_id = CAST(:buyerId AS INTEGER))
          AND (CAST(:method AS VARCHAR) IS NULL OR e.http_method = CAST(:method AS VARCHAR))
          AND (CAST(:statusCode AS INTEGER) IS NULL OR l.status_code = CAST(:statusCode AS INTEGER))
          AND (CAST(:countryCode AS VARCHAR) IS NULL OR l.country_code = CAST(:countryCode AS VARCHAR))
        """, nativeQuery = true)
    List<Object[]> fetchTrafficSummary(
            @Param("apiId") Integer apiId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("endpointId") Integer endpointId,
            @Param("buyerId") Integer buyerId,
            @Param("method") String method,
            @Param("statusCode") Integer statusCode,
            @Param("countryCode") String countryCode
    );

    // 2. Time-Series Multi-Line Chart
    @Query(value = """
        SELECT
            DATE_TRUNC(:truncUnit, (l.created_at AT TIME ZONE 'UTC') AT TIME ZONE :timezone) AS bucket,
            COUNT(*) AS api_calls,
            COUNT(*) FILTER (WHERE l.status_code >= 400) AS errors,
            COALESCE(ROUND(AVG(l.latency_ms), 2), 0) AS avg_latency_ms
        FROM api_request_logs l
        JOIN api_endpoints e ON e.id = l.endpoint_id
        WHERE l.api_id = :apiId
          AND l.created_at >= :startTime
          AND l.created_at <= :endTime
          AND (CAST(:endpointId AS INTEGER) IS NULL OR l.endpoint_id = CAST(:endpointId AS INTEGER))
          AND (CAST(:buyerId AS INTEGER) IS NULL OR l.buyer_id = CAST(:buyerId AS INTEGER))
          AND (CAST(:method AS VARCHAR) IS NULL OR e.http_method = CAST(:method AS VARCHAR))
          AND (CAST(:statusCode AS INTEGER) IS NULL OR l.status_code = CAST(:statusCode AS INTEGER))
          AND (CAST(:countryCode AS VARCHAR) IS NULL OR l.country_code = CAST(:countryCode AS VARCHAR))
        GROUP BY bucket
        ORDER BY bucket ASC
        """, nativeQuery = true)
    List<Object[]> fetchTrafficSeries(
            @Param("apiId") Integer apiId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("truncUnit") String truncUnit,
            @Param("timezone") String timezone,
            @Param("endpointId") Integer endpointId,
            @Param("buyerId") Integer buyerId,
            @Param("method") String method,
            @Param("statusCode") Integer statusCode,
            @Param("countryCode") String countryCode
    );

    // 3. Paginated Request Logs Table
    @Query(
        value = """
            SELECT
                l.id,
                l.created_at,
                u.username,
                e.path,
                p.version,
                e.http_method,
                l.status_code,
                l.country_code,
                l.latency_ms,
                l.error_type
            FROM api_request_logs l
            JOIN users u ON u.id = l.buyer_id
            JOIN api_endpoints e ON e.id = l.endpoint_id
            JOIN api_projects p ON p.id = l.api_id
            WHERE l.api_id = :apiId
              AND l.created_at >= :startTime
              AND l.created_at <= :endTime
              AND (CAST(:endpointId AS INTEGER) IS NULL OR l.endpoint_id = CAST(:endpointId AS INTEGER))
              AND (CAST(:buyerId AS INTEGER) IS NULL OR l.buyer_id = CAST(:buyerId AS INTEGER))
              AND (CAST(:method AS VARCHAR) IS NULL OR e.http_method = CAST(:method AS VARCHAR))
              AND (CAST(:statusCode AS INTEGER) IS NULL OR l.status_code = CAST(:statusCode AS INTEGER))
              AND (CAST(:countryCode AS VARCHAR) IS NULL OR l.country_code = CAST(:countryCode AS VARCHAR))
            ORDER BY l.created_at DESC
            """,
        countQuery = """
            SELECT COUNT(*)
            FROM api_request_logs l
            JOIN api_endpoints e ON e.id = l.endpoint_id
            WHERE l.api_id = :apiId
              AND l.created_at >= :startTime
              AND l.created_at <= :endTime
              AND (CAST(:endpointId AS INTEGER) IS NULL OR l.endpoint_id = CAST(:endpointId AS INTEGER))
              AND (CAST(:buyerId AS INTEGER) IS NULL OR l.buyer_id = CAST(:buyerId AS INTEGER))
              AND (CAST(:method AS VARCHAR) IS NULL OR e.http_method = CAST(:method AS VARCHAR))
              AND (CAST(:statusCode AS INTEGER) IS NULL OR l.status_code = CAST(:statusCode AS INTEGER))
              AND (CAST(:countryCode AS VARCHAR) IS NULL OR l.country_code = CAST(:countryCode AS VARCHAR))
            """,
        nativeQuery = true
    )
    Page<Object[]> fetchPaginatedLogs(
            @Param("apiId") Integer apiId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("endpointId") Integer endpointId,
            @Param("buyerId") Integer buyerId,
            @Param("method") String method,
            @Param("statusCode") Integer statusCode,
            @Param("countryCode") String countryCode,
            Pageable pageable
    );

    // 4. Filter Dropdown Queries
    @Query(value = "SELECT id, http_method, path FROM api_endpoints WHERE api_id = :apiId ORDER BY path ASC", nativeQuery = true)
    List<Object[]> findEndpointsByApiId(@Param("apiId") Integer apiId);

    @Query(value = """
        SELECT DISTINCT u.id, u.username
        FROM subscriptions s
        JOIN users u ON u.id = s.buyer_id
        WHERE s.api_id = :apiId
        ORDER BY u.username ASC
        """, nativeQuery = true)
    List<Object[]> findConsumersByApiId(@Param("apiId") Integer apiId);

    @Query(value = "SELECT DISTINCT status_code FROM api_request_logs WHERE api_id = :apiId AND status_code IS NOT NULL ORDER BY status_code ASC", nativeQuery = true)
    List<Integer> findDistinctStatusCodes(@Param("apiId") Integer apiId);

    @Query(value = "SELECT DISTINCT country_code FROM api_request_logs WHERE api_id = :apiId AND country_code IS NOT NULL ORDER BY country_code ASC", nativeQuery = true)
    List<String> findDistinctCountryCodes(@Param("apiId") Integer apiId);

    @Query(value = "SELECT version FROM api_projects WHERE id = :apiId", nativeQuery = true)
    String findApiVersion(@Param("apiId") Integer apiId);

    // 5. User Analytics Queries
    @Query(value = """
        SELECT
            COUNT(*) FILTER (WHERE status = 'ACTIVE') AS active_count,
            COUNT(*) FILTER (WHERE status <> 'ACTIVE') AS expired_count
        FROM subscriptions
        WHERE api_id = :apiId
        """, nativeQuery = true)
    List<Object[]> fetchSubscriptionCounts(@Param("apiId") Integer apiId);

    @Query(value = """
        SELECT sp.id, sp.name, sp.price, COUNT(s.id) AS sub_count
        FROM subscription_plans sp
        LEFT JOIN subscriptions s ON s.plan_id = sp.id AND s.status = 'ACTIVE'
        WHERE sp.api_id = :apiId
        GROUP BY sp.id, sp.name, sp.price
        ORDER BY sp.price ASC
        """, nativeQuery = true)
    List<Object[]> fetchPlanDistribution(@Param("apiId") Integer apiId);

    @Query(value = """
        SELECT u.id, u.username, sp.name, s.requests_used, sp.request_limit
        FROM subscriptions s
        JOIN users u ON u.id = s.buyer_id
        JOIN subscription_plans sp ON sp.id = s.plan_id
        WHERE s.api_id = :apiId AND s.status = 'ACTIVE'
        ORDER BY s.requests_used DESC
        LIMIT 10
        """, nativeQuery = true)
    List<Object[]> fetchTopConsumers(@Param("apiId") Integer apiId);

    // 6. Revenue Analytics Queries
    @Query(value = """
        SELECT
            COALESCE(SUM(pt.amount), 0),
            COALESCE(SUM(pt.platform_fee), 0),
            COALESCE(SUM(pt.seller_amount), 0)
        FROM payment_transactions pt
        JOIN subscriptions s ON s.id = pt.subscription_id
        WHERE s.api_id = :apiId
          AND pt.status = 'COMPLETED'
          AND pt.payment_date >= :startTime
          AND pt.payment_date <= :endTime
        """, nativeQuery = true)
    List<Object[]> fetchRevenueTotals(
            @Param("apiId") Integer apiId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query(value = """
        SELECT
            DATE(pt.payment_date) AS pay_date,
            COALESCE(SUM(pt.seller_amount), 0) AS net_amount,
            COUNT(pt.id) AS tx_count
        FROM payment_transactions pt
        JOIN subscriptions s ON s.id = pt.subscription_id
        WHERE s.api_id = :apiId
          AND pt.status = 'COMPLETED'
          AND pt.payment_date >= :startTime
          AND pt.payment_date <= :endTime
        GROUP BY pay_date
        ORDER BY pay_date ASC
        """, nativeQuery = true)
    List<Object[]> fetchDailyRevenueSeries(
            @Param("apiId") Integer apiId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query(value = """
        SELECT
            sp.name,
            COALESCE(SUM(pt.seller_amount), 0) AS net_revenue,
            COUNT(pt.id) AS tx_count
        FROM payment_transactions pt
        JOIN subscriptions s ON s.id = pt.subscription_id
        JOIN subscription_plans sp ON sp.id = s.plan_id
        WHERE s.api_id = :apiId
          AND pt.status = 'COMPLETED'
          AND pt.payment_date >= :startTime
          AND pt.payment_date <= :endTime
        GROUP BY sp.name
        ORDER BY net_revenue DESC
        """, nativeQuery = true)
    List<Object[]> fetchRevenueByPlan(
            @Param("apiId") Integer apiId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // 7. Increment subscription quota counter on gateway call
    @Modifying
    @Query(value = "UPDATE subscriptions SET requests_used = requests_used + 1, updated_at = CURRENT_TIMESTAMP WHERE id = :subscriptionId", nativeQuery = true)
    void incrementSubscriptionUsage(@Param("subscriptionId") Integer subscriptionId);
}