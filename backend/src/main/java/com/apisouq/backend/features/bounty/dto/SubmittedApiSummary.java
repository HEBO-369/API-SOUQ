package com.apisouq.backend.features.bounty.dto;

public record SubmittedApiSummary(
        Integer id,
        String title,
        String slug,
        String shortDescription,
        String status,
        String thumbnailUrl
) {
}
