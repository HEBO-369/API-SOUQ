package com.apisouq.backend.features.support.dto;

import com.apisouq.backend.features.support.enums.TicketCategory;

public record CreateTicketRequest(
        Integer apiId,
        TicketCategory category,
        String subject,
        String message
) {
}
