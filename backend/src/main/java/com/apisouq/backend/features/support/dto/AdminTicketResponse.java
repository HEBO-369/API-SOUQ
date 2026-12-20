package com.apisouq.backend.features.support.dto;

import com.apisouq.backend.features.support.enums.TicketCategory;
import com.apisouq.backend.features.support.enums.TicketStatus;

import java.time.LocalDateTime;

public record AdminTicketResponse(
        Integer id,
        Integer userId,
        String userEmail,
        Integer apiId,
        String apiTitle,
        TicketCategory category,
        String subject,
        String message,
        TicketStatus status,
        String adminResponse,
        LocalDateTime createdAt,
        LocalDateTime resolvedAt
) {}