package com.apisouq.backend.features.bounty.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BountySubmissionRequest(
        @NotNull(message = "API selection is required")
        Integer apiId,

        @Size(max = 50000, message = "Implementation notes must not exceed 50000 characters")
        String codePayload
) {
}
