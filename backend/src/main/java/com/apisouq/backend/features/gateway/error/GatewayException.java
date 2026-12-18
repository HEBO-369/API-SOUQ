package com.apisouq.backend.features.gateway.error;


import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class GatewayException extends RuntimeException {

    private final HttpStatus status;

    public GatewayException(
            HttpStatus status,
            String message,
            Throwable cause
    ) {
        super(message, cause);
        this.status = status;
    }
}