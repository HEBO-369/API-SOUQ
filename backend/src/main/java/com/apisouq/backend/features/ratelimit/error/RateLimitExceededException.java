package com.apisouq.backend.features.ratelimit.error;

import com.apisouq.backend.features.gateway.error.GatewayException;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class RateLimitExceededException extends GatewayException {

    private final long retryAfterSeconds;

    public RateLimitExceededException(long retryAfterSeconds) {
        super(HttpStatus.TOO_MANY_REQUESTS, "Rate limit exceeded", null);
        this.retryAfterSeconds = retryAfterSeconds;
    }
}
