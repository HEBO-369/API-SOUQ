package com.apisouq.backend.features.support.dto;

import com.apisouq.backend.features.support.enums.TicketStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateTicketStatusRequest(
        @NotNull
        TicketStatus status
) {}