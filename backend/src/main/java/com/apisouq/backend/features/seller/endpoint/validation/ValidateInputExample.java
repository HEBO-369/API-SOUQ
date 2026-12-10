package com.apisouq.backend.features.seller.endpoint.validation;

import com.apisouq.backend.features.seller.endpoint.dto.IoSchema;
import com.apisouq.backend.features.seller.validation.ErrorCollector;
import tools.jackson.databind.JsonNode;

import java.nio.charset.StandardCharsets;
import java.util.Set;

public class ValidateInputExample {

    private static final int MAX_SIZE = 50 * 1024;

    private static final Set<String> ALLOWED_FIELDS = Set.of(
            "pathParams",
            "queryParams",
            "headers",
            "body"
    );

    private final ErrorCollector errorCollector;

    public ValidateInputExample(ErrorCollector errorCollector) {
        this.errorCollector = errorCollector;
    }

    public boolean validate(JsonNode example, IoSchema ioSchema) {

        if (example == null) {
            return true;
        }

        boolean valid = true;

        // E8: Check payload size
        int size = example.toString().getBytes(StandardCharsets.UTF_8).length;

        if (size > MAX_SIZE) {
            errorCollector.add(
                    "dummyInputData",
                    "EXAMPLE_TOO_LARGE",
                    "Input example must not exceed 50KB."
            );
            valid = false;
        }

        // Root must be an object
        if (!example.isObject()) {
            errorCollector.add(
                    "dummyInputData",
                    "INVALID_EXAMPLE_SHAPE",
                    "Input example must be a JSON object."
            );
            return false;
        }

        // E1: Sections must be objects
        valid &= validateSection(example, "pathParams");
        valid &= validateSection(example, "queryParams");
        valid &= validateSection(example, "headers");

        // Check unknown root fields
        for (var field : example.properties()) {
            if (!ALLOWED_FIELDS.contains(field.getKey())) {
                errorCollector.add(
                        "dummyInputData." + field.getKey(),
                        "UNKNOWN_EXAMPLE_KEY",
                        "Unknown field in input example."
                );
                valid = false;
            }
        }

        return valid;
    }

    private boolean validateSection(JsonNode example, String sectionName) {

        JsonNode section = example.get(sectionName);

        // Section is optional
        if (section == null) {
            return true;
        }

        if (!section.isObject()) {
            errorCollector.add(
                    "dummyInputData." + sectionName,
                    "INVALID_EXAMPLE_SHAPE",
                    sectionName + " must be a JSON object."
            );
            return false;
        }

        return true;
    }
}
