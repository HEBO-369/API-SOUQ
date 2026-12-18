package com.apisouq.backend.features.ratelimit.error;

import com.apisouq.backend.features.gateway.error.GatewayException;
import org.springframework.http.HttpStatus;

public final class RateLimitErrors {

    private RateLimitErrors() {
    }

    public static GatewayException unavailable(Throwable cause) {
        return new GatewayException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Rate limiting service is temporarily unavailable",
                cause
        );
    }

    public static GatewayException quotaExceeded() {
        return new GatewayException(
                HttpStatus.TOO_MANY_REQUESTS,
                "Subscription quota exceeded",
                null
        );
    }
}
