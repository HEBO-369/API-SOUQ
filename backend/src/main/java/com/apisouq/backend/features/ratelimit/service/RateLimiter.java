package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;


//Rate limiting algorithm. FixedWindowRateLimiter is the first implementation,
// other algorithms (e.g. sliding window counter) can be added later (due to Jira story description specification ) .

public interface RateLimiter {
    boolean isAllowed(RateLimitContext context);
}
