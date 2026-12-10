package com.apisouq.backend.features.seller.endpoint.validation;

import com.apisouq.backend.features.seller.endpoint.dto.BodySpec;
import com.apisouq.backend.features.seller.endpoint.dto.BodyType;
import com.apisouq.backend.features.seller.endpoint.dto.HeaderSpec;
import com.apisouq.backend.features.seller.endpoint.dto.IoSchema;
import com.apisouq.backend.features.seller.endpoint.dto.ResponseSpec;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import tools.jackson.databind.JsonNode;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.*;

public class ValidateOutputExample {

    private final ErrorCollector errors;

    public ValidateOutputExample(ErrorCollector errors) {
        this.errors = errors;
    }

    public boolean validate(JsonNode exampleResponses, IoSchema ioSchema) {

        if (exampleResponses == null || exampleResponses.isNull()) {
            return true;
        }

        boolean ok = true;

        // The examples must be an object.
        if (!exampleResponses.isObject()) {

            errors.add(
                    "dummyOutputData",
                    "INVALID_OUTPUT_EXAMPLE",
                    "Output examples must be an object keyed by response status codes"
            );

            return false;
        }

        List<ResponseSpec> responses = ioSchema.getResponses();

        // Build a map: status code -> ResponseSpec
        Map<Integer, ResponseSpec> responseMap = new HashMap<>();

        if (responses != null) {
            for (ResponseSpec response : responses) {
                if (response.getStatus() != null) {
                    responseMap.putIfAbsent(
                            response.getStatus(),
                            response
                    );
                }
            }
        }

        // X6: Check total examples size.
        int totalSize = exampleResponses.toString()
                .getBytes(StandardCharsets.UTF_8).length;

        if (totalSize > EndPointValidationConstants.MAX_TOTAL_EXAMPLES_SIZE) {

            errors.add(
                    "dummyOutputData",
                    "EXAMPLE_TOO_LARGE",
                    "Total output examples size must not exceed 200 KB"
            );

            ok = false;
        }

        Iterator<String> statusCodes =
                exampleResponses.propertyNames().iterator();

        while (statusCodes.hasNext()) {

            String statusKey = statusCodes.next();

            JsonNode example = exampleResponses.get(statusKey);

            // X6: Check individual example size.
            int exampleSize = example.toString()
                    .getBytes(StandardCharsets.UTF_8).length;

            if (exampleSize > EndPointValidationConstants.MAX_EXAMPLE_SIZE) {

                errors.add(
                        "dummyOutputData." + statusKey,
                        "EXAMPLE_TOO_LARGE",
                        "Each output example must not exceed 50 KB"
                );

                ok = false;
            }

            // X1: Status must be an integer and defined in ioSchema.responses.
            Integer status;

            try {
                status = Integer.parseInt(statusKey);
            } catch (NumberFormatException e) {

                errors.add(
                        "dummyOutputData." + statusKey,
                        "UNKNOWN_RESPONSE_STATUS",
                        "Example key must be a valid response status code"
                );

                ok = false;
                continue;
            }

            ResponseSpec response = responseMap.get(status);

            if (response == null) {

                errors.add(
                        "dummyOutputData." + statusKey,
                        "UNKNOWN_RESPONSE_STATUS",
                        "Response status " + status + " is not defined in ioSchema.responses"
                );

                ok = false;
                continue;
            }

            // Each example must be an object.
            if (example == null || !example.isObject()) {

                errors.add(
                        "dummyOutputData." + statusKey,
                        "EXAMPLE_BODY_MISMATCH",
                        "Response example must be an object"
                );

                ok = false;
                continue;
            }

            // X2: Validate example headers.
            if (!validateHeaders(
                    example,
                    response,
                    statusKey
            )) {
                ok = false;
            }

            // X3, X4, X5: Validate example body.
            if (!validateBody(
                    example,
                    response.getBody(),
                    statusKey
            )) {
                ok = false;
            }
        }

        return ok;
    }


    // =========================
    // X2: Headers
    // =========================

    private boolean validateHeaders(
            JsonNode example,
            ResponseSpec response,
            String statusKey
    ) {

        JsonNode headersNode = example.get("headers");

        if (headersNode == null) {
            return true;
        }

        boolean ok = true;

        if (!headersNode.isObject()) {

            errors.add(
                    "dummyOutputData." + statusKey + ".headers",
                    "UNKNOWN_EXAMPLE_HEADER",
                    "Example headers must be an object"
            );

            return false;
        }

        List<HeaderSpec> definedHeaders = response.getHeaders();

        Iterator<String> headerNames =
                headersNode.propertyNames().iterator();

        while (headerNames.hasNext()) {

            String headerName = headerNames.next();

            JsonNode headerValue = headersNode.get(headerName);

            boolean isDefined = false;

            if (definedHeaders != null) {
                for (HeaderSpec header : definedHeaders) {

                    if (header.getName() != null
                            && header.getName().equalsIgnoreCase(headerName)) {

                        isDefined = true;
                        break;
                    }
                }
            }

            if (!isDefined) {

                errors.add(
                        "dummyOutputData." + statusKey + ".headers." + headerName,
                        "UNKNOWN_EXAMPLE_HEADER",
                        "Header is not defined in this response: " + headerName
                );

                ok = false;
            }

            if (headerValue == null || !headerValue.isTextual()) {

                errors.add(
                        "dummyOutputData." + statusKey + ".headers." + headerName,
                        "UNKNOWN_EXAMPLE_HEADER",
                        "Example header value must be a string"
                );

                ok = false;
            }
        }

        return ok;
    }


    // =========================
    // X3, X4, X5: Body
    // =========================

    private boolean validateBody(
            JsonNode example,
            BodySpec bodySpec,
            String statusKey
    ) {

        boolean hasBody = example.has("body");

        JsonNode bodyExample = example.get("body");

        // X5: No body is allowed when type is NONE.
        if (bodySpec == null || bodySpec.getType() == BodyType.NONE) {

            if (hasBody) {

                errors.add(
                        "dummyOutputData." + statusKey + ".body",
                        "EXAMPLE_BODY_NOT_ALLOWED",
                        "This response does not allow a body"
                );

                return false;
            }

            return true;
        }

        if (!hasBody) {
            return true;
        }

        // X3: Validate body type.
        boolean matchesType = switch (bodySpec.getType()) {

            case TEXT -> bodyExample != null
                    && bodyExample.isTextual();

            case JSON -> bodyExample != null
                    && (bodyExample.isObject() || bodyExample.isArray());

            case NONE -> false;
        };

        if (!matchesType) {

            errors.add(
                    "dummyOutputData." + statusKey + ".body",
                    "EXAMPLE_BODY_MISMATCH",
                    "Example body does not match response body type: "
                            + bodySpec.getType()
            );

            return false;
        }

        // X4: If schema exists, validate the example against it.
        JsonNode schema = bodySpec.getSchema();

        if (schema != null && !schema.isNull()) {

            if (!matchesSchema(
                    bodyExample,
                    schema,
                    "dummyOutputData." + statusKey + ".body",
                    1
            )) {

                errors.add(
                        "dummyOutputData." + statusKey + ".body",
                        "EXAMPLE_SCHEMA_MISMATCH",
                        "Example body does not match the defined response schema"
                );

                return false;
            }
        }

        return true;
    }


    // =========================
    // X4: Schema Instance Validation
    // =========================

    private boolean matchesSchema(
            JsonNode value,
            JsonNode schema,
            String field,
            int depth
    ) {

        if (value == null || value.isNull()
                || schema == null || !schema.isObject()) {
            return false;
        }

        if (depth > EndPointValidationConstants.MAX_DEPTH) {
            return false;
        }

        JsonNode typeNode = schema.get("type");

        if (typeNode == null || !typeNode.isTextual()) {
            return false;
        }

        String type = typeNode.asText();

        // Check the basic type first.
        if (!matchesSchemaType(value, type)) {
            return false;
        }

        // Check enum.
        JsonNode enumValues = schema.get("enum");

        if (enumValues != null) {

            if (!enumValues.isArray() || !contains(enumValues,value) ) {
                return false;
            }
        }

        // Object validation.
        if (type.equals("object")) {

            JsonNode properties = schema.get("properties");

            // Check required properties.
            JsonNode required = schema.get("required");

            if (required != null) {

                if (!required.isArray()) {
                    return false;
                }

                for (JsonNode requiredName : required) {

                    if (!requiredName.isTextual()) {
                        return false;
                    }

                    if (!value.has(requiredName.asText())) {
                        return false;
                    }
                }
            }

            // Validate defined properties.
            if (properties != null) {

                if (!properties.isObject()) {
                    return false;
                }

                Iterator<String> propertyNames =
                        properties.propertyNames().iterator();

                while (propertyNames.hasNext()) {

                    String propertyName = propertyNames.next();

                    // Optional properties do not have to exist.
                    if (!value.has(propertyName)) {
                        continue;
                    }

                    if (!matchesSchema(
                            value.get(propertyName),
                            properties.get(propertyName),
                            field + "." + propertyName,
                            depth + 1
                    )) {
                        return false;
                    }
                }
            }
        }

        // Array validation.
        if (type.equals("array")) {

            JsonNode itemsSchema = schema.get("items");

            if (itemsSchema == null) {
                return false;
            }

            for (int i = 0; i < value.size(); i++) {

                if (!matchesSchema(
                        value.get(i),
                        itemsSchema,
                        field + "[" + i + "]",
                        depth + 1
                )) {
                    return false;
                }
            }
        }

        // String format validation.
        if (type.equals("string")) {

            JsonNode format = schema.get("format");

            if (format != null) {

                if (!format.isTextual()
                        || !matchesFormat(value.asText(), format.asText())) {
                    return false;
                }
            }
        }

        return true;
    }


    // =========================
    // Type Matching
    // =========================

    private boolean matchesSchemaType(
            JsonNode value,
            String type
    ) {

        return switch (type) {

            case "object" -> value.isObject();

            case "array" -> value.isArray();

            case "string" -> value.isTextual();

            case "integer" -> value.isIntegralNumber();

            case "number" -> value.isNumber();

            case "boolean" -> value.isBoolean();

            default -> false;
        };
    }


    // =========================
    // Format Matching
    // =========================

    private boolean matchesFormat(
            String value,
            String format
    ) {

        try {

            return switch (format) {

                case "date" -> {
                    LocalDate.parse(value);
                    yield true;
                }

                case "date-time" -> {
                    OffsetDateTime.parse(value);
                    yield true;
                }

                case "uuid" -> {
                    UUID.fromString(value);
                    yield true;
                }

                case "email" ->
                        value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

                default -> false;
            };

        } catch (Exception e) {
            return false;
        }
    }
    private boolean contains(JsonNode array, JsonNode value) {

        for (JsonNode element : array) {

            if (element.equals(value)) {
                return true;
            }
        }

        return false;
    }
}
