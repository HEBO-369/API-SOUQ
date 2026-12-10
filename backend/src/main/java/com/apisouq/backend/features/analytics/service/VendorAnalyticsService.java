package com.apisouq.backend.features.analytics.service;

import com.apisouq.backend.features.analytics.dto.*;
import com.apisouq.backend.features.analytics.repository.VendorAnalyticsRepository;
import com.apisouq.backend.features.analytics.repository.ApiRequestLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VendorAnalyticsService {

    private final VendorAnalyticsRepository analyticsRepository;
    private final ApiRequestLogRepository logRepository;

    public TrafficOverviewResponse getTrafficOverview(Integer apiId, Integer sellerId, AnalyticsFilterRequest filter) {
        verifyOwnership(apiId, sellerId);

        TimeWindow window = resolveTimeWindow(filter.getRange(), filter.getTimezone());
        String method = normalizeBlank(filter.getMethod());
        String countryCode = normalizeBlank(filter.getCountryCode());

        List<Object[]> summaryRows = logRepository.fetchTrafficSummary(
                apiId, window.startUtc(), window.endUtc(),
                filter.getEndpointId(), filter.getBuyerId(), method, filter.getStatusCode(), countryCode
        );

        Object[] summary = summaryRows.isEmpty() ? new Object[9] : summaryRows.get(0);

        List<TrafficBucketDto> series = logRepository.fetchTrafficSeries(
                apiId, window.startUtc(), window.endUtc(), window.truncUnit(), window.timezone(),
                filter.getEndpointId(), filter.getBuyerId(), method, filter.getStatusCode(), countryCode
        ).stream().map(row -> TrafficBucketDto.builder()
                .timestamp(toLocalDateTime(row[0]))
                .apiCalls(toLong(row[1]))
                .errors(toLong(row[2]))
                .avgLatencyMs(toBigDecimal(row[3]))
                .build()
        ).toList();

        return TrafficOverviewResponse.builder()
                .totalCalls(toLong(summary[0]))
                .errorRatePct(toBigDecimal(summary[1]))
                .avgLatencyMs(toBigDecimal(summary[2]))
                .granularity(window.truncUnit())
                .series(series)
                .uniqueEndpoints(toLong(summary[3]))
                .uniqueConsumers(toLong(summary[4]))
                .uniqueVersions(toLong(summary[5]))
                .uniqueMethods(toLong(summary[6]))
                .uniqueResponses(toLong(summary[7]))
                .uniqueLocations(toLong(summary[8]))
                .build();
    }

    public Page<RequestLogResponse> getPaginatedLogs(Integer apiId, Integer sellerId, AnalyticsFilterRequest filter, int page, int size) {
        verifyOwnership(apiId, sellerId);

        TimeWindow window = resolveTimeWindow(filter.getRange(), filter.getTimezone());
        String method = normalizeBlank(filter.getMethod());
        String countryCode = normalizeBlank(filter.getCountryCode());

        return logRepository.fetchPaginatedLogs(
                apiId, window.startUtc(), window.endUtc(),
                filter.getEndpointId(), filter.getBuyerId(), method, filter.getStatusCode(), countryCode,
                PageRequest.of(page, Math.min(size, 100))
        ).map(row -> RequestLogResponse.builder()
                .id(toLong(row[0]))
                .createdAt(toLocalDateTime(row[1]))
                .consumerUsername((String) row[2])
                .endpointPath((String) row[3])
                .apiVersion((String) row[4])
                .httpMethod((String) row[5])
                .statusCode(row[6] != null ? ((Number) row[6]).intValue() : null)
                .countryCode((String) row[7])
                .latencyMs(row[8] != null ? ((Number) row[8]).intValue() : null)
                .errorType((String) row[9])
                .build()
        );
    }

    public FilterOptionsResponse getFilterOptions(Integer apiId, Integer sellerId) {
        verifyOwnership(apiId, sellerId);

        var endpoints = logRepository.findEndpointsByApiId(apiId).stream()
                .map(r -> new FilterOptionsResponse.EndpointOption(
                        ((Number) r[0]).intValue(),
                        (String) r[1],
                        (String) r[2]
                )).toList();

        var consumers = logRepository.findConsumersByApiId(apiId).stream()
                .map(r -> new FilterOptionsResponse.ConsumerOption(
                        ((Number) r[0]).intValue(),
                        (String) r[1]
                )).toList();

        var methods = endpoints.stream()
                .map(FilterOptionsResponse.EndpointOption::getMethod)
                .distinct()
                .sorted()
                .toList();

        return FilterOptionsResponse.builder()
                .endpoints(endpoints)
                .consumers(consumers)
                .methods(methods)
                .statusCodes(logRepository.findDistinctStatusCodes(apiId))
                .countryCodes(logRepository.findDistinctCountryCodes(apiId))
                .currentVersion(logRepository.findApiVersion(apiId))
                .build();
    }

    public UserAnalyticsResponse getUserAnalytics(Integer apiId, Integer sellerId) {
        verifyOwnership(apiId, sellerId);

        List<Object[]> counts = logRepository.fetchSubscriptionCounts(apiId);
        Object[] countRow = counts.isEmpty() ? new Object[]{0L, 0L} : counts.get(0);

        var plans = logRepository.fetchPlanDistribution(apiId).stream()
                .map(r -> new UserAnalyticsResponse.PlanDistribution(
                        ((Number) r[0]).intValue(),
                        (String) r[1],
                        toBigDecimal(r[2]),
                        toLong(r[3])
                )).toList();

        var topConsumers = logRepository.fetchTopConsumers(apiId).stream()
                .map(r -> new UserAnalyticsResponse.TopConsumer(
                        ((Number) r[0]).intValue(),
                        (String) r[1],
                        (String) r[2],
                        r[3] != null ? ((Number) r[3]).intValue() : 0,
                        r[4] != null ? ((Number) r[4]).intValue() : null
                )).toList();

        return UserAnalyticsResponse.builder()
                .activeSubscriptions(toLong(countRow[0]))
                .expiredSubscriptions(toLong(countRow[1]))
                .planBreakdown(plans)
                .topConsumers(topConsumers)
                .build();
    }

    public RevenueAnalyticsResponse getRevenueAnalytics(Integer apiId, Integer sellerId, String range) {
        verifyOwnership(apiId, sellerId);

        TimeWindow window = resolveTimeWindow(range, "UTC");
        List<Object[]> totalsList = logRepository.fetchRevenueTotals(apiId, window.startUtc(), window.endUtc());
        Object[] totals = totalsList.isEmpty() ? new Object[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO} : totalsList.get(0);

        var series = logRepository.fetchDailyRevenueSeries(apiId, window.startUtc(), window.endUtc()).stream()
                .map(r -> new RevenueAnalyticsResponse.DailyRevenue(
                        ((Date) r[0]).toLocalDate(),
                        toBigDecimal(r[1]),
                        toLong(r[2])
                )).toList();

        var byPlan = logRepository.fetchRevenueByPlan(apiId, window.startUtc(), window.endUtc()).stream()
                .map(r -> new RevenueAnalyticsResponse.PlanRevenue(
                        (String) r[0],
                        toBigDecimal(r[1]),
                        toLong(r[2])
                )).toList();

        return RevenueAnalyticsResponse.builder()
                .grossRevenue(toBigDecimal(totals[0]))
                .platformFees(toBigDecimal(totals[1]))
                .netSellerRevenue(toBigDecimal(totals[2]))
                .revenueSeries(series)
                .revenueByPlan(byPlan)
                .build();
    }

    private void verifyOwnership(Integer apiId, Integer sellerId) {
        if (!analyticsRepository.isOwner(apiId, sellerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to analytics for this API");
        }
    }

    private TimeWindow resolveTimeWindow(String range, String rawTimezone) {
        String validTimezone = "UTC";
        if (rawTimezone != null && !rawTimezone.isBlank()) {
            try {
                validTimezone = ZoneId.of(rawTimezone.trim()).getId();
            } catch (Exception ignored) {
                validTimezone = "UTC";
            }
        }

        LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);
        String normalizedRange = (range == null) ? "7d" : range.trim().toLowerCase();

        return switch (normalizedRange) {
            case "1h"  -> new TimeWindow(nowUtc.minusHours(1), nowUtc, "minute", validTimezone);
            case "3h"  -> new TimeWindow(nowUtc.minusHours(3), nowUtc, "hour", validTimezone);
            case "12h" -> new TimeWindow(nowUtc.minusHours(12), nowUtc, "hour", validTimezone);
            case "24h" -> new TimeWindow(nowUtc.minusHours(24), nowUtc, "hour", validTimezone);
            case "30d" -> new TimeWindow(nowUtc.minusDays(30), nowUtc, "day", validTimezone);
            case "90d" -> new TimeWindow(nowUtc.minusDays(90), nowUtc, "day", validTimezone);
            default    -> new TimeWindow(nowUtc.minusDays(7), nowUtc, "day", validTimezone);
        };
    }

    private String normalizeBlank(String val) {
        return (val == null || val.isBlank()) ? null : val.trim().toUpperCase();
    }

    private long toLong(Object val) {
        return val == null ? 0L : ((Number) val).longValue();
    }

    private BigDecimal toBigDecimal(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof BigDecimal bd) return bd;
        return new BigDecimal(val.toString());
    }

    private LocalDateTime toLocalDateTime(Object val) {
        if (val instanceof Timestamp ts) return ts.toLocalDateTime();
        if (val instanceof LocalDateTime ldt) return ldt;
        return null;
    }

    private record TimeWindow(LocalDateTime startUtc, LocalDateTime endUtc, String truncUnit, String timezone) {}
}