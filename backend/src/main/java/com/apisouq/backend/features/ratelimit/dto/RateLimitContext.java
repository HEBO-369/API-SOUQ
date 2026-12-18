package com.apisouq.backend.features.ratelimit.dto;

import java.time.LocalDateTime;

public record RateLimitContext(
        Integer subscriptionId,
        Integer requestLimit,
        Integer rateLimitPerMinute,
        LocalDateTime endDate
) {
}
