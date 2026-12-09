package com.apisouq.backend.features.seller.endpoint.validation;

import com.apisouq.backend.features.seller.endpoint.dto.BodySpec;
import com.apisouq.backend.features.seller.endpoint.dto.BodyType;
import com.apisouq.backend.features.seller.entity.HttpMethod;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import tools.jackson.databind.JsonNode;

import java.nio.charset.StandardCharsets;
import java.util.*;


public class ValidateBody {


    private final ErrorCollector errors;

    public ValidateBody(ErrorCollector errors) {
        this.errors = errors;
    }


    public boolean validateRequestBody(
            BodySpec body,
            HttpMethod method
    ) {

        if (body == null) {
            return true;
        }

        boolean ok = true;

        if (!validateBodyType(body)) {
            ok = false;
        }

        if (body.getType() == null) {
            return false;
        }

        if (!validateNoneBody(body)) {
            ok = false;
        }

        if (!validateContentType(body)) {
            ok = false;
        }

        if (!validateSchemaPresence(body)) {
            ok = false;
        }

        if (!isAbsent(body.getSchema())) {

            if (!validateInternalSchema(body.getSchema())) {
                ok = false;
            }
        }

        // GET and DELETE cannot have request bodies
        if ((method == HttpMethod.GET || method == HttpMethod.DELETE)
                && body.getType() != BodyType.NONE) {

            errors.add(
                    "body.type",
                    "BODY_NOT_ALLOWED_FOR_METHOD",
                    "GET and DELETE requests must have NONE body type"
            );

            ok = false;
        }

        return ok;
    }

    // =========================
    // Response Body
    // =========================

    public boolean validateResponseBody(BodySpec body) {

        if (body == null) {
            return true;
        }

        boolean ok = true;

        if (!validateBodyType(body)) {
            ok = false;
        }

        if (body.getType() == null) {
            return false;
        }

        if (!validateNoneBody(body)) {
            ok = false;
        }

        if (!validateContentType(body)) {
            ok = false;
        }

        if (body.getRequired() != null) {

            errors.add(
                    "body.required",
                    "NOT_ALLOWED_FOR_RESPONSE_BODY",
                    "Required field is not allowed for response bodies"
            );

            ok = false;
        }

        if (!validateSchemaPresence(body)) {
            ok = false;
        }

        if (!isAbsent(body.getSchema())) {

            if (!validateInternalSchema(body.getSchema())) {
                ok = false;
            }
        }

        return ok;
    }

    private boolean validateBodyType(BodySpec body) {

        if (body.getType() == null) {

            errors.add(
                    "body.type",
                    "INVALID_BODY_TYPE",
                    "Body type is required and must be NONE, TEXT or JSON"
            );

            return false;
        }

        return true;
    }


    private boolean validateNoneBody(BodySpec body) {

        if (body.getType() != BodyType.NONE) {
            return true;
        }

        boolean ok = true;

        if (body.getContentType() != null) {

            errors.add(
                    "body.contentType",
                    "FIELD_NOT_ALLOWED_FOR_NONE",
                    "contentType is not allowed for NONE body"
            );

            ok = false;
        }

        if (body.getRequired() != null) {

            errors.add(
                    "body.required",
                    "FIELD_NOT_ALLOWED_FOR_NONE",
                    "required is not allowed for NONE body"
            );

            ok = false;
        }

        if (!isAbsent(body.getSchema())) {

            errors.add(
                    "body.schema",
                    "FIELD_NOT_ALLOWED_FOR_NONE",
                    "schema is not allowed for NONE body"
            );

            ok = false;
        }

        if (body.getDescription() != null) {

            errors.add(
                    "body.description",
                    "FIELD_NOT_ALLOWED_FOR_NONE",
                    "description is not allowed for NONE body"
            );

            ok = false;
        }

        return ok;
    }


    private boolean validateContentType(BodySpec body) {

        if (body.getType() == BodyType.NONE) {
            return true;
        }

        String contentType = body.getContentType();

        if (contentType == null) {
            return true;
        }

        String normalized = contentType.trim().toLowerCase(Locale.ROOT);

        boolean supported = switch (body.getType()) {

            case TEXT -> EndPointValidationConstants.TEXT_CONTENT_TYPES.contains(normalized);

            case JSON -> normalized.equals("application/json");

            case NONE -> true;
        };

        if (!supported) {

            errors.add(
                    "body.contentType",
                    "UNSUPPORTED_CONTENT_TYPE",
                    "Content type is not supported for " + body.getType()
            );

            return false;
        }

        return true;
    }

    // =========================
    // B4
    // =========================

    private boolean validateSchemaPresence(BodySpec body) {

        if (body.getType() == BodyType.TEXT
                && !isAbsent(body.getSchema())) {

            errors.add(
                    "body.schema",
                    "SCHEMA_NOT_ALLOWED",
                    "Schema is not allowed for TEXT body"
            );

            return false;
        }

        return true;
    }

    // =========================
    // B6 + S1 - S9
    // =========================

    private boolean validateInternalSchema(JsonNode schema) {

        if (isAbsent(schema)) {
            return true;
        }

        boolean ok = true;

        // S1: Check size before traversing.
        int size = schema.toString()
                .getBytes(StandardCharsets.UTF_8).length;

        if (size > EndPointValidationConstants.MAX_SCHEMA_SIZE) {

            errors.add(
                    "body.schema",
                    "SCHEMA_TOO_LARGE",
                    "Schema size must not exceed 50 KB"
            );

            return false;
        }

        // S9: Root must be object or array.
        JsonNode rootType = schema.get("type");

        if (rootType == null || !rootType.isTextual()
                || !(rootType.asText().equals("object")
                || rootType.asText().equals("array"))) {

            errors.add(
                    "body.schema.type",
                    "INVALID_SCHEMA_ROOT",
                    "Root schema type must be object or array"
            );

            ok = false;
        }

        if (!validateSchemaNode(schema, "body.schema", 1)) {
            ok = false;
        }

        return ok;
    }

    // =========================
    // Recursive Validation
    // =========================

    private boolean validateSchemaNode(
            JsonNode node,
            String field,
            int depth
    ) {

        boolean ok = true;

        // S2: Maximum nesting depth.
        if (depth > EndPointValidationConstants.MAX_DEPTH) {

            errors.add(
                    field,
                    "SCHEMA_TOO_DEEP",
                    "Schema nesting depth must not exceed 6 levels"
            );

            return false;
        }

        if (node == null || !node.isObject()) {

            errors.add(
                    field,
                    "INVALID_SCHEMA_TYPE",
                    "Every schema node must be an object"
            );

            return false;
        }

        // S3: Allowed keywords only..
        Collection<String> fieldNames = node.propertyNames();

        Iterator<String> fields = node.propertyNames().iterator();
        while (fields.hasNext()) {

            String keyword = fields.next();

            if (!EndPointValidationConstants.ALLOWED_KEYWORDS.contains(keyword)) {

                errors.add(
                        field + "." + keyword,
                        "UNSUPPORTED_SCHEMA_KEYWORD",
                        "Unsupported schema keyword: " + keyword
                );

                ok = false;
            }
        }

        // S4: Every node must have a valid type.
        JsonNode typeNode = node.get("type");

        if (typeNode == null
                || !typeNode.isTextual()
                || !EndPointValidationConstants.ALLOWED_SCHEMA_TYPES.contains(typeNode.asText())) {

            errors.add(
                    field + ".type",
                    "INVALID_SCHEMA_TYPE",
                    "Schema node must have a supported type"
            );

            return false;
        }

        String type = typeNode.asText();

        // S5: Validate object required fields.
        if (type.equals("object")) {

            if (!validateObjectRequired(node, field)) {
                ok = false;
            }

            JsonNode properties = node.get("properties");

            if (properties != null) {

                if (!properties.isObject()) {

                    errors.add(
                            field + ".properties",
                            "INVALID_SCHEMA_TYPE",
                            "Properties must be an object"
                    );

                    ok = false;

                } else {

                    Collection<String> fieldNames2 = node.propertyNames();

                    Iterator<String> names = properties.propertyNames().iterator();
//                    Iterator<String> names = properties.fieldNames();

                    while (names.hasNext()) {

                        String name = names.next();

                        if (!validateSchemaNode(
                                properties.get(name),
                                field + ".properties." + name,
                                depth + 1
                        )) {
                            ok = false;
                        }
                    }
                }
            }
        }

        // S6: Arrays require items.
        if (type.equals("array")) {

            JsonNode items = node.get("items");

            if (items == null) {

                errors.add(
                        field + ".items",
                        "ARRAY_ITEMS_REQUIRED",
                        "Array schema must contain an items definition"
                );

                ok = false;

            } else {

                if (!validateSchemaNode(
                        items,
                        field + ".items",
                        depth + 1
                )) {
                    ok = false;
                }
            }
        }

        // S7: Enum values must match type.
        JsonNode enumValues = node.get("enum");

        if (enumValues != null) {

            if (!enumValues.isArray() || enumValues.isEmpty()) {

                errors.add(
                        field + ".enum",
                        "INVALID_SCHEMA_ENUM",
                        "Enum must be a non-empty array"
                );

                ok = false;

            } else {

                for (int i = 0; i < enumValues.size(); i++) {

                    if (!matchesSchemaType(enumValues.get(i), type)) {

                        errors.add(
                                field + ".enum[" + i + "]",
                                "INVALID_SCHEMA_ENUM",
                                "Enum value must match schema type: " + type
                        );

                        ok = false;
                    }
                }
            }
        }

        // S8: Format is allowed for string only.
        JsonNode format = node.get("format");

        if (format != null) {

            if (!format.isTextual()
                    || !type.equals("string")
                    || !EndPointValidationConstants.ALLOWED_FORMATS.contains(format.asText())) {

                errors.add(
                        field + ".format",
                        "UNSUPPORTED_FORMAT",
                        "Format must be date-time, date, email or uuid and requires string type"
                );

                ok = false;
            }
        }

        return ok;
    }

    // =========================
    // S5
    // =========================

    private boolean validateObjectRequired(
            JsonNode node,
            String field
    ) {

        JsonNode required = node.get("required");
        JsonNode properties = node.get("properties");

        if (required == null) {
            return true;
        }

        boolean ok = true;

        if (!required.isArray()) {

            errors.add(
                    field + ".required",
                    "REQUIRED_NOT_IN_PROPERTIES",
                    "Required must be an array"
            );

            return false;
        }

        Set<String> seen = new HashSet<>();

        for (int i = 0; i < required.size(); i++) {

            JsonNode item = required.get(i);

            if (!item.isTextual()) {

                errors.add(
                        field + ".required[" + i + "]",
                        "REQUIRED_NOT_IN_PROPERTIES",
                        "Required entries must be strings"
                );

                ok = false;
                continue;
            }

            String name = item.asText();

            if (!seen.add(name)) {

                errors.add(
                        field + ".required[" + i + "]",
                        "REQUIRED_NOT_IN_PROPERTIES",
                        "Duplicate required property: " + name
                );

                ok = false;
            }

            if (properties == null
                    || !properties.isObject()
                    || !properties.has(name)) {

                errors.add(
                        field + ".required[" + i + "]",
                        "REQUIRED_NOT_IN_PROPERTIES",
                        "Required property does not exist in properties: " + name
                );

                ok = false;
            }
        }

        return ok;
    }

    // =========================
    // Type Matching
    // =========================

    private boolean matchesSchemaType(
            JsonNode value,
            String type
    ) {

        if (value == null || value.isNull()) {
            return false;
        }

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

    private boolean isAbsent(JsonNode node) {
        return node == null || node.isNull();
    }
}