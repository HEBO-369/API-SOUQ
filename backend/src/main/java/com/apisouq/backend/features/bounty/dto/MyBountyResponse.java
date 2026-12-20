package com.apisouq.backend.features.bounty.dto;

import com.apisouq.backend.features.bounty.enums.BountyStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MyBountyResponse(
        Integer id,
        String title,
        String requirements,
        BigDecimal rewardAmount,
        BountyStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        long submissionsCount,
        boolean editable,
        String rejectionReason
) {
}
