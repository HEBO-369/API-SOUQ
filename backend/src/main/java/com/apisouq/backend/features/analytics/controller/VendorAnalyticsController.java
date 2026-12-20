package com.apisouq.backend.features.analytics.controller;

import com.apisouq.backend.features.analytics.dto.*;
import com.apisouq.backend.features.analytics.service.VendorAnalyticsService;
import com.apisouq.backend.features.auth.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vendor/apis/{apiId}/analytics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")

public class VendorAnalyticsController {

    private final VendorAnalyticsService analyticsService;

    @GetMapping("/traffic")
    public ResponseEntity<TrafficOverviewResponse> getTrafficOverview(
            @PathVariable Integer apiId,
            @ModelAttribute AnalyticsFilterRequest filter,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(
                analyticsService.getTrafficOverview(apiId, currentUser.getId(), filter)
        );
    }

    @GetMapping("/logs")
    public ResponseEntity<Page<RequestLogResponse>> getRequestLogs(
            @PathVariable Integer apiId,
            @ModelAttribute AnalyticsFilterRequest filter,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(
                analyticsService.getPaginatedLogs(apiId, currentUser.getId(), filter, page, size)
        );
    }

    @GetMapping("/filters")
    public ResponseEntity<FilterOptionsResponse> getFilterOptions(
            @PathVariable Integer apiId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(
                analyticsService.getFilterOptions(apiId, currentUser.getId())
        );
    }

    @GetMapping("/users")
    public ResponseEntity<UserAnalyticsResponse> getUserAnalytics(
            @PathVariable Integer apiId,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(
                analyticsService.getUserAnalytics(apiId, currentUser.getId())
        );
    }

    @GetMapping("/revenue")
    public ResponseEntity<RevenueAnalyticsResponse> getRevenueAnalytics(
            @PathVariable Integer apiId,
            @RequestParam(defaultValue = "30d") String range,
            @AuthenticationPrincipal UserEntity currentUser
    ) {
        return ResponseEntity.ok(
                analyticsService.getRevenueAnalytics(apiId, currentUser.getId(), range)
        );
    }
}