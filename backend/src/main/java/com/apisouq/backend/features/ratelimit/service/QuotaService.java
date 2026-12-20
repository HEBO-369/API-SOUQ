package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;

public interface QuotaService {
    boolean hasRemaining(RateLimitContext context);

   // Counts one successful (2xx) request AFTER forwarding.
    void recordSuccess(RateLimitContext context);
}
