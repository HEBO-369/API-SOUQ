package com.apisouq.backend.features.adminreview.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AdminProjectSummaryDto(
        Integer id,
        String title,
        String slug,
        String sellerName,
        List<String> categories,
        String hostingType,
        String state,
        String status,
        String thumbnailUrl,
        LocalDateTime submittedAt
) {
}
