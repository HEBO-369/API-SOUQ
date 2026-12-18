package com.apisouq.backend.features.bounty.dto;

import com.apisouq.backend.features.bounty.enums.BountySubmissionStatus;

import java.time.LocalDateTime;

public record BountySubmissionResponse(
        Integer id,
        Integer bountyId,
        Integer sellerId,
        String sellerUsername,
        String sellerName,
        Integer apiId,
        SubmittedApiSummary api,
        String codePayload,
        BountySubmissionStatus status,
        LocalDateTime submissionDate,
        LocalDateTime updatedAt
) {
}
