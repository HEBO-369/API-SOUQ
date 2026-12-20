package com.apisouq.backend.common.exception;

public class ApiProjectNotFoundException extends RuntimeException {
    public ApiProjectNotFoundException(String message) {
        super(message);
    }
}
