package com.apisouq.backend.common.exception;

public class InvalidFilterException extends RuntimeException {
    public InvalidFilterException() {
        super("Status filter is not allowed");
    }
}
