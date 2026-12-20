package com.apisouq.backend.features.adminreview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectProjectRequest(
        @NotBlank(message = "A rejection reason is required")
        @Size(max = 1000, message = "The rejection reason must be 1000 characters or fewer")
        String reason
) {
}
