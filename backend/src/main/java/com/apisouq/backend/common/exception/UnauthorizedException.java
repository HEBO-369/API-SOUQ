package com.apisouq.backend.common.exception;

public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException() {
        super("Authentication is required");
    }
}
