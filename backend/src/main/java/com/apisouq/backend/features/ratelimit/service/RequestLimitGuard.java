package com.apisouq.backend.features.ratelimit.service;

import com.apisouq.backend.features.ratelimit.RateLimitKeys;
import com.apisouq.backend.features.ratelimit.dto.RateLimitContext;
import com.apisouq.backend.features.ratelimit.error.RateLimitErrors;
import com.apisouq.backend.features.ratelimit.error.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class RequestLimitGuard {

    private final QuotaService quotaService;
    private final RateLimiter rateLimiter;
    private final Clock clock;

    public void checkBeforeForward(RateLimitContext context) {
        if (!quotaService.hasRemaining(context)) {
            throw RateLimitErrors.quotaExceeded();
        }
        if (!rateLimiter.isAllowed(context)) {
            throw new RateLimitExceededException(secondsUntilWindowEnds());
        }
    }

    public void recordAfterResponse(RateLimitContext context, int statusCode) {
        if (statusCode >= 200 && statusCode < 300) {
            quotaService.recordSuccess(context);
        }
    }

    long secondsUntilWindowEnds() {
        long nowSeconds = clock.millis() / 1000;
        return RateLimitKeys.WINDOW_SECONDS - (nowSeconds % RateLimitKeys.WINDOW_SECONDS);
    }
}
