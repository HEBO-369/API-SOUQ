package com.apisouq.backend.features.marktplace.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ApiDetailsDto(
        Integer id,
        String title,
        String slug,
        String description,
        String hostingType,
        String status,
        String thumbnailUrl,
        BigDecimal startingPrice,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        SellerSummaryDto seller,
        List<String> categories,
        List<String> languages,
        List<String> frameworks,
        ApiAnalyticsDto analytics,
        List<ApiEndpointDto> endpoints,
        List<ApiMediaDto> media,
        List<SubscriptionPlanDto> plans
) {}
