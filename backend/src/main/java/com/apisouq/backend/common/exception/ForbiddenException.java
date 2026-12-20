package com.apisouq.backend.common.exception;

public class ForbiddenException extends RuntimeException {
    public ForbiddenException() {
        super("Buyer role is required");
    }
}
