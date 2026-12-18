package com.apisouq.backend.features.apikey.errors;

public class ApiKeyLookupException extends RuntimeException {

  public ApiKeyLookupException(
          String message,
          Throwable cause
  ) {
    super(message, cause);
  }
}