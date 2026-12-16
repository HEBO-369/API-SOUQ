package com.apisouq.backend.features.adminreview.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record AdminProjectDetailsDto(
        Integer id,
        String title,
        String description,
        String shortDescription,
        String hostingType,
        String externalBaseUrl,
        String slug,
        String thumbnailUrl,
        String state,
        String status,
        LocalDateTime submittedAt,
        LocalDateTime publishedAt,
        SellerSummary seller,
        List<String> categories,
        List<PlanDto> plans,
        List<EndpointDto> endpoints,
        List<MediaDto> media,
        ReviewInfo review
) {
    public record SellerSummary(Integer id, String name, String email) {}
    public record PlanDto(Integer id, String name, BigDecimal price, Integer requestLimit,
                          Integer rateLimitPerMinute, Integer durationDays, Boolean isActive) {}
    public record EndpointDto(Integer id, String name, String httpMethod, String path,
                              String description, Boolean isActive) {}
    public record MediaDto(Integer id, String url, String type) {}
    public record ReviewInfo(String rejectionReason, Integer reviewedBy,
                             String reviewedByName, LocalDateTime reviewedAt) {}
}
