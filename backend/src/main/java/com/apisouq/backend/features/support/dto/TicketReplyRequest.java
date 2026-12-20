package com.apisouq.backend.features.support.dto;

import jakarta.validation.constraints.NotBlank;

public record TicketReplyRequest(
        @NotBlank
        String adminResponse
) {}