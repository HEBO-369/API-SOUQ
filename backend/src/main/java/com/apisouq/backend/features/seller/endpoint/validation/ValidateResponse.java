package com.apisouq.backend.features.seller.endpoint.validation;
import com.apisouq.backend.features.seller.endpoint.dto.BodyType;
import com.apisouq.backend.features.seller.endpoint.dto.ResponseSpec;
import com.apisouq.backend.features.seller.validation.ErrorCollector;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ValidateResponse {

    private final ValidateBody validateBody;
    private final HeaderValidator headerValidator;
    private final ErrorCollector errorCollector;

    public ValidateResponse(
            ValidateBody validateBody,
            HeaderValidator headerValidator,
            ErrorCollector errorCollector
    ) {
        this.validateBody = validateBody;
        this.headerValidator = headerValidator;
        this.errorCollector = errorCollector;
    }

    public boolean validate(List<ResponseSpec> responses) {

        if (responses == null) {
            return true;
        }

        boolean valid = true;

        // R7: Maximum 20 responses
        if (responses.size() > 20) {
            errorCollector.add(
                    "ioSchema.responses",
                    "TOO_MANY_RESPONSES",
                    "A maximum of 20 responses is allowed."
            );
            valid = false;
        }

        Set<Integer> usedStatuses = new HashSet<>();

        for (int i = 0; i < responses.size(); i++) {

            ResponseSpec response = responses.get(i);

            String field = "ioSchema.responses[" + i + "]";

            if (response == null) {
                errorCollector.add(
                        field,
                        "INVALID_RESPONSE",
                        "Response cannot be null."
                );
                valid = false;
                continue;
            }

            valid &= validateStatus(response.getStatus(), field, usedStatuses);

            valid &= validateDescription(response.getDescription(), field);

            // R4: Validate response headers
            valid &= headerValidator.validate(response.getHeaders());

// R5: Response body is required
            if (response.getBody() == null) {

                errorCollector.add(
                        field + ".body",
                        "RESPONSE_BODY_REQUIRED",
                        "Response body definition is required."
                );

                valid = false;

            } else {

                // Validate the response body definition
                valid &= validateBody.validateResponseBody(response.getBody());
            }

// R6: Certain status codes must have NONE body
            valid &= validateBodyStatus(response, field);
        }

        return valid;
    }

    private boolean validateStatus(
            Integer status,
            String field,
            Set<Integer> usedStatuses
    ) {

        if (status == null || status < 100 || status > 599) {
            errorCollector.add(
                    field + ".status",
                    "INVALID_STATUS",
                    "Status must be an integer between 100 and 599."
            );
            return false;
        }

        if (!usedStatuses.add(status)) {
            errorCollector.add(
                    field + ".status",
                    "DUPLICATE_STATUS",
                    "Response status must be unique."
            );
            return false;
        }

        return true;
    }

    private boolean validateDescription(String description, String field) {

        if (description == null ||
                description.isBlank() ||
                description.length() > 500) {

            errorCollector.add(
                    field + ".description",
                    "RESPONSE_DESCRIPTION_REQUIRED",
                    "Description is required and must not exceed 500 characters."
            );

            return false;
        }

        return true;
    }
    private boolean validateBodyStatus(
            ResponseSpec response,
            String field
    ) {

        Integer status = response.getStatus();

        if (status == null) {
            return true;
        }

        boolean bodyNotAllowed =
                (status >= 100 && status <= 199)
                        || status == 204
                        || status == 304;

        if (!bodyNotAllowed) {
            return true;
        }

        if (response.getBody() == null
                || response.getBody().getType() != BodyType.NONE) {

            errorCollector.add(
                    field + ".body.type",
                    "BODY_NOT_ALLOWED_FOR_STATUS",
                    "This status code requires body type NONE."
            );

            return false;
        }

        return true;
    }
}