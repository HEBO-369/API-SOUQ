package com.apisouq.backend.features.marktplace.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ApiDetailsDTO(
        Integer id,
        String title,
        String description,
        String hostingType,
        String slug,
        String status,
        String thumbnailUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        SellerSummary seller,
        List<String> categories,
        List<String> languages,
        List<String> frameworks,
        List<EndpointItem> endpoints,
        List<PlanItem> plans,
        List<MediaItem> media
) {
    public record SellerSummary(Integer id, String name) {}

    public record EndpointItem(
            Integer id,
            String httpMethod,
            String path,
            Map<String, Object> ioSchema,
            Map<String, Object> dummyInputData
    ) {}

    public record PlanItem(
            Integer id,
            String name,
            BigDecimal price,
            Integer requestLimit,
            Integer rateLimitPerMinute,
            Integer durationDays
    ) {}

    public record MediaItem(
            Integer id,
            String mediaUrl,
            String mediaType
    ) {}
}