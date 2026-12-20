package com.apisouq.backend.features.adminreview.dto;

import com.apisouq.backend.features.bounty.enums.BountyStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminBountyDto(
        Integer id,
        String title,
        String requirements,
        BigDecimal rewardAmount,
        Integer buyerId,
        String buyerUsername,
        BountyStatus status,
        String rejectionReason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
