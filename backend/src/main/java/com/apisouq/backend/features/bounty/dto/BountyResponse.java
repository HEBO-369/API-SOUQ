package com.apisouq.backend.features.bounty.dto;

import com.apisouq.backend.features.bounty.enums.BountyStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BountyResponse(
        Integer id,
        String title,
        String requirements,
        BigDecimal rewardAmount,
        BountyStatus status,
        LocalDateTime createdAt,
        long submissionsCount,
        String buyerUsername,
        Integer buyerId
) {
}
