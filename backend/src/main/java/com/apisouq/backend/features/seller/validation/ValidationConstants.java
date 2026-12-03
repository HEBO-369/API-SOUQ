package com.apisouq.backend.features.seller.validation;

import java.util.Set;

public class ValidationConstants {
    private ValidationConstants(){}
    public static final int MIN_SLUG_LENGTH = 3;
    public static final int MAX_SLUG_LENGTH = 40;

    public static final Set<String> RESERVED_SLUGS = Set.of(
            "admin",
            "api",
            "login",
            "register",
            "health",
            "docs",
            "static"
    );
    public static final String SLUG_REGEX =
            "^[a-z0-9]+(?:-[a-z0-9]+)*$";



    public static final int MAX_PATH_LENGTH = 200;



    public static final Set<Integer> ALLOWED_PORTS = Set.of(
            443
    );



    public static final int MAX_IO_SCHEMA_SIZE = 100 * 1024;

    public static final int MAX_SCHEMA_DEPTH = 10;



    public static final Set<String> PARAM_TYPES = Set.of(
            "string",
            "integer",
            "number",
            "boolean",
            "array"
    );



    public static final Set<String> SCHEMA_TYPES = Set.of(
            "object",
            "array",
            "string",
            "integer",
            "number",
            "boolean",
            "null"
    );



    public static final Set<String> TEXT_CONTENT_TYPES = Set.of(
            "text/plain"
    );


    public static final Set<String> JSON_CONTENT_TYPES = Set.of(
            "application/json"
    );





    public static final Set<String> RESERVED_HEADERS = Set.of(
            "host",
            "content-length",
            "authorization",
            "x-api-key",
            "x-gateway-secret"
    );
    public static final Set<String> NOT_ALLOWED_LOCAL_HOST = Set.of(
            "localhost"
    );
}
