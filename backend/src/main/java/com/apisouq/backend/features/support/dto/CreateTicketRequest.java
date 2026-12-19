package com.apisouq.backend.features.support.dto;

import com.apisouq.backend.features.support.enums.TicketCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateTicketRequest(
        @NotNull(message = "API is required")
        Integer apiId,

        @NotNull(message = "Category is required")
        TicketCategory category,

        @NotBlank(message = "Subject is required")
        @Size(max = 255, message = "Subject must not exceed 255 characters")
        String subject,

        @NotBlank(message = "Message is required")
        String message
) {
    public CreateTicketRequest {
        subject = subject == null ? null : subject.trim();
        message = message == null ? null : message.trim();
    }
}
